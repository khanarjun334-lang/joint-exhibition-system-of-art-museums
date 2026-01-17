package com.artmuseum.service;

import com.artmuseum.dto.ExhibitionDTO;
import com.artmuseum.vo.ArtworkVO;
import com.artmuseum.vo.ExhibitionVO;
import com.artmuseum.vo.TimeSlotVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.time.LocalDate;
import java.util.List;

/**
 * 展览服务接口
 */
public interface ExhibitionService {

    /**
     * 分页查询展览(管理端)
     */
    IPage<ExhibitionVO> page(Integer pageNum, Integer pageSize, String name, Long museumId, Integer status);

    /**
     * 分页查询已发布展览(前台)
     */
    IPage<ExhibitionVO> pagePublished(Integer pageNum, Integer pageSize, String name, Long museumId);

    /**
     * 根据ID查询展览详情
     */
    ExhibitionVO getById(Long id);

    /**
     * 创建展览
     */
    void create(ExhibitionDTO dto);

    /**
     * 更新展览
     */
    void update(ExhibitionDTO dto);

    /**
     * 删除展览
     */
    void delete(Long id);

    /**
     * 发布展览
     */
    void publish(Long id);

    /**
     * 获取展览艺术品列表
     */
    List<ArtworkVO> getArtworks(Long exhibitionId);

    /**
     * 添加艺术品到展览
     */
    void addArtwork(Long exhibitionId, Long artworkId);

    /**
     * 从展览移除艺术品
     */
    void removeArtwork(Long exhibitionId, Long artworkId);

    /**
     * 提交展览审核
     */
    void submitForAudit(Long id);

    /**
     * 审核展览
     * @param id 展览ID
     * @param approved 是否通过
     * @param rejectReason 拒绝原因(拒绝时必填)
     */
    void audit(Long id, Boolean approved, String rejectReason);

    /**
     * 增加浏览次数
     * @param id 展览ID
     * @return 更新后的浏览次数
     */
    Integer incrementViewCount(Long id);

    /**
     * 检查指定日期是否为休息日
     * @param id 展览ID
     * @param visitDate 参观日期
     * @return true-是休息日, false-不是休息日
     */
    boolean isClosedDay(Long id, LocalDate visitDate);

    /**
     * 获取可用时段列表
     * @param exhibitionId 展览ID
     * @param visitDate 参观日期
     * @return 可用时段列表
     */
    List<TimeSlotVO> getAvailableTimeSlots(Long exhibitionId, LocalDate visitDate);
}
