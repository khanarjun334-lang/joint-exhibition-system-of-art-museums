package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.dto.ExhibitionDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.ExhibitionArtwork;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.ExhibitionArtworkMapper;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.service.ExhibitionService;
import com.artmuseum.vo.ArtworkVO;
import com.artmuseum.vo.ExhibitionVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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

    @Override
    public IPage<ExhibitionVO> page(Integer pageNum, Integer pageSize, String name, Long museumId, Integer status) {
        Page<Exhibition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Exhibition> wrapper = new LambdaQueryWrapper<>();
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
        BeanUtils.copyProperties(dto, exhibition);
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    public void delete(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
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
        return artworks.stream().map(this::toArtworkVO).collect(Collectors.toList());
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
}
