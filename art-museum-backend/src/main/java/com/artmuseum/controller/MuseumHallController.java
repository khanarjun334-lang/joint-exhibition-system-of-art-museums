package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.MuseumHallDTO;
import com.artmuseum.service.MuseumHallService;
import com.artmuseum.vo.MuseumHallVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MuseumHallController {

    @Autowired
    private MuseumHallService hallService;

    @GetMapping("/museums/{museumId}/halls")
    public Result<List<MuseumHallVO>> getByMuseum(@PathVariable Long museumId) {
        List<MuseumHallVO> list = hallService.getByMuseum(museumId);
        return Result.success(list);
    }

    @PostMapping("/museums/{museumId}/halls")
    public Result<Void> create(@PathVariable Long museumId, @RequestBody MuseumHallDTO dto) {
        dto.setMuseumId(museumId);
        hallService.create(dto);
        return Result.success();
    }

    @PutMapping("/halls/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MuseumHallDTO dto) {
        dto.setId(id);
        hallService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/halls/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        hallService.delete(id);
        return Result.success();
    }
}
