package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.dto.CategoryDTO;
import com.artmuseum.entity.Category;
import com.artmuseum.mapper.CategoryMapper;
import com.artmuseum.service.CategoryService;
import com.artmuseum.vo.CategoryVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<CategoryVO> list() {
        List<Category> categories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)
        );
        return categories.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<CategoryVO> tree() {
        List<Category> categories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)
        );
        List<CategoryVO> voList = categories.stream().map(this::toVO).collect(Collectors.toList());
        return buildTree(voList);
    }

    @Override
    public CategoryVO getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        return toVO(category);
    }

    @Override
    public void create(CategoryDTO dto) {
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        categoryMapper.insert(category);
    }

    @Override
    public void update(CategoryDTO dto) {
        Category category = categoryMapper.selectById(dto.getId());
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, category);
        categoryMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        // 检查是否有子分类
        Long childCount = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>().eq(Category::getParentId, id)
        );
        if (childCount > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_CHILDREN);
        }
        // 检查是否有艺术品使用该分类
        int artworkCount = categoryMapper.countArtworkByCategoryId(id);
        if (artworkCount > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_ARTWORK);
        }
        categoryMapper.deleteById(id);
    }

    private CategoryVO toVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }

    /**
     * 构建树形结构
     */
    private List<CategoryVO> buildTree(List<CategoryVO> list) {
        Map<Long, List<CategoryVO>> parentMap = list.stream()
            .collect(Collectors.groupingBy(CategoryVO::getParentId));
        
        list.forEach(vo -> vo.setChildren(parentMap.get(vo.getId())));
        
        return list.stream()
            .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0L)
            .collect(Collectors.toList());
    }
}
