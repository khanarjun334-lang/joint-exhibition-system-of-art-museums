package com.artmuseum.service.impl;

import com.artmuseum.dto.ArtistDTO;
import com.artmuseum.entity.Artist;
import com.artmuseum.mapper.ArtistMapper;
import com.artmuseum.service.ArtistService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

@Service
public class ArtistServiceImpl extends ServiceImpl<ArtistMapper, Artist> implements ArtistService {

    @Override
    public IPage<Artist> page(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<Artist> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Artist::getName, keyword)
                   .or().like(Artist::getNameEn, keyword);
        }
        wrapper.orderByDesc(Artist::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<Artist> listAll() {
        LambdaQueryWrapper<Artist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Artist::getStatus, 1)
               .orderByAsc(Artist::getName);
        return list(wrapper);
    }

    @Override
    public void create(ArtistDTO dto) {
        Artist artist = new Artist();
        BeanUtils.copyProperties(dto, artist);
        artist.setStatus(1);
        save(artist);
    }

    @Override
    public void update(ArtistDTO dto) {
        Artist artist = new Artist();
        BeanUtils.copyProperties(dto, artist);
        updateById(artist);
    }
}
