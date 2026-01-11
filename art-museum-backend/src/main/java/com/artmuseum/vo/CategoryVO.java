package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 分类VO
 */
@Data
public class CategoryVO {

    private Long id;

    private Long parentId;

    private String name;

    private Integer sort;

    private LocalDateTime createTime;

    /**
     * 子分类列表(树形结构用)
     */
    private List<CategoryVO> children;
}
