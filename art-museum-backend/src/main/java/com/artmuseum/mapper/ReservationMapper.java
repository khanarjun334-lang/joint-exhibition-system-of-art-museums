package com.artmuseum.mapper;

import com.artmuseum.entity.Reservation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

/**
 * 预约Mapper
 */
@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    /**
     * 统计某展览某日期的预约人数
     */
    @Select("SELECT COALESCE(SUM(visitor_count), 0) FROM biz_reservation WHERE exhibition_id = #{exhibitionId} AND visit_date = #{visitDate} AND status = 1")
    int countReservedByDate(@Param("exhibitionId") Long exhibitionId, @Param("visitDate") LocalDate visitDate);
}
