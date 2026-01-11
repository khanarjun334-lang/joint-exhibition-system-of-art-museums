package com.artmuseum.service;

import com.artmuseum.dto.CategoryDTO;
import com.artmuseum.vo.CategoryVO;
import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 查询所有分类列表
     */
    List<CategoryVO> list();

    /**
     * 查询分类树形结构
     */
    List<CategoryVO> tree();

    /**
     * 根据ID查询分类
     */
    CategoryVO getById(Long id);

    /**
     * 创建分类
     */
    void create(CategoryDTO dto);

    /**
     * 更新分类
     */
    void update(CategoryDTO dto);

    /**
     * 删除分类
     */
    void delete(Long id);
}
