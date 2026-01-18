package com.artmuseum.mapper;

import com.artmuseum.entity.Reservation;
import com.artmuseum.vo.DailyTrend;
import com.artmuseum.vo.StatusDistribution;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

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

    /**
     * 统计某展览某日期某时段的预约人数
     */
    @Select("SELECT COALESCE(SUM(visitor_count), 0) FROM biz_reservation WHERE exhibition_id = #{exhibitionId} AND visit_date = #{visitDate} AND visit_time = #{visitTime} AND status = 1")
    int countReservedByDateAndTime(@Param("exhibitionId") Long exhibitionId, @Param("visitDate") LocalDate visitDate, @Param("visitTime") String visitTime);

    /**
     * 统计某展览某日期某时段的预约人数（带行锁，用于并发控制）
     * 使用 SELECT FOR UPDATE 锁定相关记录，防止并发预约导致超额
     */
    @Select("SELECT COALESCE(SUM(visitor_count), 0) FROM biz_reservation WHERE exhibition_id = #{exhibitionId} AND visit_date = #{visitDate} AND visit_time = #{visitTime} AND status = 1 FOR UPDATE")
    int countReservedByDateAndTimeWithLock(@Param("exhibitionId") Long exhibitionId, @Param("visitDate") LocalDate visitDate, @Param("visitTime") String visitTime);

    /**
     * 统计某展览某日期的预约人数（带行锁，用于并发控制）
     * 使用 SELECT FOR UPDATE 锁定相关记录，防止并发预约导致超额
     */
    @Select("SELECT COALESCE(SUM(visitor_count), 0) FROM biz_reservation WHERE exhibition_id = #{exhibitionId} AND visit_date = #{visitDate} AND status = 1 FOR UPDATE")
    int countReservedByDateWithLock(@Param("exhibitionId") Long exhibitionId, @Param("visitDate") LocalDate visitDate);

    /**
     * 统计今日预约数（指定美术馆，通过展览关联）
     */
    Long countTodayByMuseum(@Param("museumId") Long museumId);

    /**
     * 统计今日签到数（指定美术馆，通过展览关联）
     */
    Long countTodayCheckInsByMuseum(@Param("museumId") Long museumId);

    /**
     * 获取近7日预约趋势（指定美术馆，通过展览关联）
     */
    List<DailyTrend> getLast7DaysTrendByMuseum(@Param("museumId") Long museumId);

    /**
     * 获取预约状态分布（指定美术馆，通过展览关联）
     */
    List<StatusDistribution> getStatusDistributionByMuseum(@Param("museumId") Long museumId);
}
