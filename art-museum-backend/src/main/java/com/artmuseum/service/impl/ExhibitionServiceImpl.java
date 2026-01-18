package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.dto.ExhibitionDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.Category;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.ExhibitionArtwork;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.CategoryMapper;
import com.artmuseum.mapper.ExhibitionArtworkMapper;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.mapper.ReservationMapper;
import com.artmuseum.service.ExhibitionService;
import com.artmuseum.vo.ArtworkVO;
import com.artmuseum.vo.ExhibitionVO;
import com.artmuseum.vo.TimeSlotVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 展览服务实现类
 */
@Service
public class ExhibitionServiceImpl implements ExhibitionService {

    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Autowired
    private ExhibitionArtworkMapper exhibitionArtworkMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Override
    public IPage<ExhibitionVO> page(Integer pageNum, Integer pageSize, String name, Long museumId, Integer status) {
        Page<Exhibition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Exhibition> wrapper = new LambdaQueryWrapper<>();
        
        // 应用数据范围过滤
        if (!DataScopeContext.isSkipFilter()) {
            Long scopeMuseumId = DataScopeContext.getMuseumId();
            if (scopeMuseumId != null) {
                wrapper.eq(Exhibition::getMuseumId, scopeMuseumId);
            }
        }
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Exhibition::getName, name);
        }
        if (museumId != null) {
            wrapper.eq(Exhibition::getMuseumId, museumId);
        }
        if (status != null) {
            wrapper.eq(Exhibition::getStatus, status);
        }
        wrapper.orderByDesc(Exhibition::getCreateTime);
        IPage<Exhibition> exhibitionPage = exhibitionMapper.selectPage(page, wrapper);
        return exhibitionPage.convert(this::toVO);
    }

    @Override
    public IPage<ExhibitionVO> pagePublished(Integer pageNum, Integer pageSize, String name, Long museumId) {
        Page<Exhibition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Exhibition> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Exhibition::getName, name);
        }
        if (museumId != null) {
            wrapper.eq(Exhibition::getMuseumId, museumId);
        }
        // 只查询已发布和进行中的展览
        wrapper.in(Exhibition::getStatus, 1, 2);
        wrapper.orderByDesc(Exhibition::getStartDate);
        IPage<Exhibition> exhibitionPage = exhibitionMapper.selectPage(page, wrapper);
        return exhibitionPage.convert(this::toVO);
    }

    @Override
    public ExhibitionVO getById(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        ExhibitionVO vo = toVO(exhibition);
        // 获取展览艺术品列表
        vo.setArtworks(getArtworks(id));
        return vo;
    }

    @Override
    public void create(ExhibitionDTO dto) {
        // 自动设置museumId（美术馆管理员/员工）
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null) {
                dto.setMuseumId(museumId);
            }
        }
        
        Exhibition exhibition = new Exhibition();
        BeanUtils.copyProperties(dto, exhibition);
        exhibition.setStatus(0); // 草稿状态
        exhibition.setIsJoint(0);
        exhibition.setViewCount(0); // 初始化浏览次数为0
        exhibitionMapper.insert(exhibition);
    }

    @Override
    public void update(ExhibitionDTO dto) {
        Exhibition exhibition = exhibitionMapper.selectById(dto.getId());
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        
        // 数据权限检查：美术馆管理员/员工只能修改本馆展览
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(exhibition.getMuseumId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }
        
        BeanUtils.copyProperties(dto, exhibition);
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    public void delete(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        
        // 数据权限检查：美术馆管理员/员工只能删除本馆展览
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null && !museumId.equals(exhibition.getMuseumId())) {
                throw new BusinessException(ResultCode.NO_PERMISSION);
            }
        }
        
        // 删除展览艺术品关联
        exhibitionArtworkMapper.delete(
            new LambdaQueryWrapper<ExhibitionArtwork>().eq(ExhibitionArtwork::getExhibitionId, id)
        );
        exhibitionMapper.deleteById(id);
    }

    @Override
    public void publish(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        if (exhibition.getStatus() != 0) {
            throw new BusinessException(ResultCode.EXHIBITION_STATUS_ERROR);
        }
        exhibition.setStatus(1); // 已发布
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    public List<ArtworkVO> getArtworks(Long exhibitionId) {
        List<ExhibitionArtwork> relations = exhibitionArtworkMapper.selectList(
            new LambdaQueryWrapper<ExhibitionArtwork>()
                .eq(ExhibitionArtwork::getExhibitionId, exhibitionId)
                .orderByAsc(ExhibitionArtwork::getSort)
        );
        if (relations.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> artworkIds = relations.stream()
            .map(ExhibitionArtwork::getArtworkId)
            .collect(Collectors.toList());
        List<Artwork> artworks = artworkMapper.selectBatchIds(artworkIds);
        
        // Create a map for quick lookup and preserve sort order
        Map<Long, Artwork> artworkMap = artworks.stream()
            .collect(Collectors.toMap(Artwork::getId, artwork -> artwork));
        
        // Build result list in the correct sort order with sort field included
        return relations.stream()
            .map(relation -> {
                Artwork artwork = artworkMap.get(relation.getArtworkId());
                if (artwork != null) {
                    ArtworkVO vo = toArtworkVO(artwork);
                    vo.setSort(relation.getSort());
                    return vo;
                }
                return null;
            })
            .filter(vo -> vo != null)
            .collect(Collectors.toList());
    }

    @Override
    public void addArtwork(Long exhibitionId, Long artworkId) {
        // 检查展览是否存在
        Exhibition exhibition = exhibitionMapper.selectById(exhibitionId);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        // 检查艺术品是否存在
        Artwork artwork = artworkMapper.selectById(artworkId);
        if (artwork == null) {
            throw new BusinessException(ResultCode.ARTWORK_NOT_FOUND);
        }
        // 检查是否已添加
        Long count = exhibitionArtworkMapper.selectCount(
            new LambdaQueryWrapper<ExhibitionArtwork>()
                .eq(ExhibitionArtwork::getExhibitionId, exhibitionId)
                .eq(ExhibitionArtwork::getArtworkId, artworkId)
        );
        if (count > 0) {
            return; // 已存在，不重复添加
        }
        ExhibitionArtwork relation = new ExhibitionArtwork();
        relation.setExhibitionId(exhibitionId);
        relation.setArtworkId(artworkId);
        relation.setSort(0);
        exhibitionArtworkMapper.insert(relation);
    }

    @Override
    public void removeArtwork(Long exhibitionId, Long artworkId) {
        exhibitionArtworkMapper.delete(
            new LambdaQueryWrapper<ExhibitionArtwork>()
                .eq(ExhibitionArtwork::getExhibitionId, exhibitionId)
                .eq(ExhibitionArtwork::getArtworkId, artworkId)
        );
    }

    private ExhibitionVO toVO(Exhibition exhibition) {
        ExhibitionVO vo = new ExhibitionVO();
        BeanUtils.copyProperties(exhibition, vo);
        // 获取美术馆名称
        if (exhibition.getMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(exhibition.getMuseumId());
            if (museum != null) {
                vo.setMuseumName(museum.getName());
            }
        }
        // 设置状态文本
        vo.setStatusText(getStatusText(exhibition.getStatus()));
        return vo;
    }

    private ArtworkVO toArtworkVO(Artwork artwork) {
        ArtworkVO vo = new ArtworkVO();
        BeanUtils.copyProperties(artwork, vo);
        // 获取分类名称
        if (artwork.getCategoryId() != null) {
            Category category = categoryMapper.selectById(artwork.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        // 获取美术馆名称
        if (artwork.getMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(artwork.getMuseumId());
            if (museum != null) {
                vo.setMuseumName(museum.getName());
            }
        }
        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "草稿";
            case 1: return "待审核";
            case 2: return "已发布";
            case 3: return "进行中";
            case 4: return "已结束";
            case 5: return "已拒绝";
            default: return "";
        }
    }

    @Override
    public void submitForAudit(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        // 只有草稿或已拒绝状态可以提交审核
        if (exhibition.getStatus() != 0 && exhibition.getStatus() != 5) {
            throw new BusinessException(ResultCode.EXHIBITION_STATUS_ERROR);
        }
        exhibition.setStatus(1); // 待审核
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    public void audit(Long id, Boolean approved, String rejectReason) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        // 只有待审核状态可以审核
        if (exhibition.getStatus() != 1) {
            throw new BusinessException(ResultCode.EXHIBITION_STATUS_ERROR);
        }
        if (approved) {
            exhibition.setStatus(2); // 已发布
        } else {
            if (!StringUtils.hasText(rejectReason)) {
                throw new BusinessException("拒绝原因不能为空");
            }
            exhibition.setStatus(5); // 已拒绝
            exhibition.setRejectReason(rejectReason);
        }
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    public Integer incrementViewCount(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        // 增加浏览次数
        Integer currentCount = exhibition.getViewCount() != null ? exhibition.getViewCount() : 0;
        exhibition.setViewCount(currentCount + 1);
        exhibitionMapper.updateById(exhibition);
        return exhibition.getViewCount();
    }

    @Override
    public boolean isClosedDay(Long id, LocalDate visitDate) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        
        // 如果没有设置休息日，则不休息
        if (!StringUtils.hasText(exhibition.getClosedDays())) {
            return false;
        }
        
        // 获取参观日期是星期几
        DayOfWeek dayOfWeek = visitDate.getDayOfWeek();
        String closedDays = exhibition.getClosedDays().toLowerCase();
        
        // 检查是否匹配休息日
        // 支持格式：周一、Monday、星期一、1等
        switch (dayOfWeek) {
            case MONDAY:
                return closedDays.contains("周一") || closedDays.contains("星期一") || 
                       closedDays.contains("monday") || closedDays.contains("1");
            case TUESDAY:
                return closedDays.contains("周二") || closedDays.contains("星期二") || 
                       closedDays.contains("tuesday") || closedDays.contains("2");
            case WEDNESDAY:
                return closedDays.contains("周三") || closedDays.contains("星期三") || 
                       closedDays.contains("wednesday") || closedDays.contains("3");
            case THURSDAY:
                return closedDays.contains("周四") || closedDays.contains("星期四") || 
                       closedDays.contains("thursday") || closedDays.contains("4");
            case FRIDAY:
                return closedDays.contains("周五") || closedDays.contains("星期五") || 
                       closedDays.contains("friday") || closedDays.contains("5");
            case SATURDAY:
                return closedDays.contains("周六") || closedDays.contains("星期六") || 
                       closedDays.contains("saturday") || closedDays.contains("6");
            case SUNDAY:
                return closedDays.contains("周日") || closedDays.contains("星期日") || 
                       closedDays.contains("sunday") || closedDays.contains("7") || closedDays.contains("0");
            default:
                return false;
        }
    }

    @Override
    public List<TimeSlotVO> getAvailableTimeSlots(Long exhibitionId, LocalDate visitDate) {
        // 1. 获取展览信息并验证
        Exhibition exhibition = exhibitionMapper.selectById(exhibitionId);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }

        // 2. 检查是否为休息日
        if (isClosedDay(exhibitionId, visitDate)) {
            return new ArrayList<>(); // 休息日返回空列表
        }

        // 3. 解析开放时间
        if (!StringUtils.hasText(exhibition.getDailyOpenTime())) {
            return new ArrayList<>(); // 未设置开放时间，返回空列表
        }

        String[] timeParts = exhibition.getDailyOpenTime().split("-");
        if (timeParts.length != 2) {
            // 格式不正确，记录日志并返回空列表
            return new ArrayList<>();
        }

        LocalTime startTime;
        LocalTime endTime;
        try {
            startTime = LocalTime.parse(timeParts[0].trim());
            endTime = LocalTime.parse(timeParts[1].trim());
        } catch (Exception e) {
            // 解析失败，返回空列表
            return new ArrayList<>();
        }

        // 4. 生成时段列表（按小时）
        List<TimeSlotVO> timeSlots = new ArrayList<>();
        LocalTime currentSlotStart = startTime;
        
        while (currentSlotStart.isBefore(endTime)) {
            LocalTime currentSlotEnd = currentSlotStart.plusHours(1);
            if (currentSlotEnd.isAfter(endTime)) {
                currentSlotEnd = endTime;
            }

            String timeSlot = String.format("%02d:%02d-%02d:%02d",
                    currentSlotStart.getHour(), currentSlotStart.getMinute(),
                    currentSlotEnd.getHour(), currentSlotEnd.getMinute());

            // 5. 查询该时段的预约数量
            int bookedCount = reservationMapper.countReservedByDateAndTime(
                    exhibitionId, visitDate, timeSlot);

            // 6. 计算剩余容量
            Integer dailyLimit = exhibition.getDailyLimit() != null ? exhibition.getDailyLimit() : 0;
            int availableCount = Math.max(0, dailyLimit - bookedCount);
            boolean available = availableCount > 0;

            // 7. 如果是今天，过滤掉已过去的时段
            if (visitDate.equals(LocalDate.now())) {
                LocalTime now = LocalTime.now();
                if (currentSlotStart.isBefore(now) || currentSlotStart.equals(now)) {
                    available = false; // 已过去的时段不可预约
                }
            }

            // 8. 创建TimeSlotVO
            TimeSlotVO slotVO = new TimeSlotVO();
            slotVO.setTimeSlot(timeSlot);
            slotVO.setTotalCapacity(dailyLimit);
            slotVO.setBookedCount(bookedCount);
            slotVO.setAvailableCount(availableCount);
            slotVO.setAvailable(available);

            timeSlots.add(slotVO);

            // 移动到下一个时段
            currentSlotStart = currentSlotEnd;
        }

        return timeSlots;
    }
}
