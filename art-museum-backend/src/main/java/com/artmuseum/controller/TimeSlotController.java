package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.TimeSlotDTO;
import com.artmuseum.service.TimeSlotService;
import com.artmuseum.vo.ReservationTimeSlotVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TimeSlotController {

    @Autowired
    private TimeSlotService timeSlotService;

    @GetMapping("/exhibitions/{exhibitionId}/time-slots")
    public Result<List<ReservationTimeSlotVO>> getByExhibition(@PathVariable Long exhibitionId) {
        List<ReservationTimeSlotVO> list = timeSlotService.getByExhibition(exhibitionId);
        return Result.success(list);
    }

    @GetMapping("/exhibitions/{exhibitionId}/time-slots/{date}")
    public Result<List<ReservationTimeSlotVO>> getByExhibitionAndDate(
            @PathVariable Long exhibitionId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<ReservationTimeSlotVO> list = timeSlotService.getByExhibitionAndDate(exhibitionId, date);
        return Result.success(list);
    }

    @PostMapping("/exhibitions/{exhibitionId}/time-slots")
    public Result<Void> create(@PathVariable Long exhibitionId, @RequestBody TimeSlotDTO dto) {
        dto.setExhibitionId(exhibitionId);
        timeSlotService.create(dto);
        return Result.success();
    }

    @PutMapping("/time-slots/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody TimeSlotDTO dto) {
        dto.setId(id);
        timeSlotService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/time-slots/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        timeSlotService.delete(id);
        return Result.success();
    }
}
