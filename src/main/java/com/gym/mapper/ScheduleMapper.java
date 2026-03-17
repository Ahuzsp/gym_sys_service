package com.gym.mapper;

import com.gym.dto.ScheduleRequestDto;
import com.gym.entity.Schedule;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

public interface ScheduleMapper {

  @Select("SELECT * FROM gym_schedules WHERE id = #{id}")
  Schedule findById(Integer id);

  @Select("SELECT s.*, c.name as course_name, c.cover_url as course_cover_url, c.duration, c.calories, " +
    "c.description as course_description, st.username as coach_name, st.real_name as coach_real_name " +
    "FROM gym_schedules s " +
    "LEFT JOIN gym_courses c ON s.course_id = c.id " +
    "LEFT JOIN gym_staffs st ON s.coach_id = st.id " +
    "WHERE s.id = #{id}")
  Schedule findDetailById(Integer id);

  /**
   * 查询某一天的排班（带课程和教练信息）
   */
  List<Schedule> findByDate(@Param("scheduleDate") String scheduleDate);

  /**
   * 查询某一天的排班（带课程和教练信息，支持条件过滤）
   */
  List<Schedule> findByDateWithConditions(@Param("params") Map<String, Object> params);

  /**
   * 统计某月每天的排班数量
   */
  List<Map<String, Object>> countByMonth(@Param("year") Integer year, @Param("month") Integer month);

  /**
   * 统计某月每天的总排班数
   */
  Integer countByMonthTotal(@Param("year") Integer year, @Param("month") Integer month);

  @Insert("INSERT INTO gym_schedules (course_id, schedule_date, start_time, end_time, coach_id, " +
    "max_participants, current_participants, status, created_at, updated_at) " +
    "VALUES (#{courseId}, #{scheduleDate}, #{startTime}, #{endTime}, #{coachId}, " +
    "#{maxParticipants}, #{currentParticipants}, #{status}, #{createdAt}, #{updatedAt})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(Schedule schedule);

  @Update("UPDATE gym_schedules SET course_id=#{courseId}, schedule_date=#{scheduleDate}, " +
    "start_time=#{startTime}, end_time=#{endTime}, coach_id=#{coachId}, max_participants=#{maxParticipants}, " +
    "status=#{status}, updated_at=#{updatedAt} WHERE id=#{id}")
  int update(Schedule schedule);

  @Update("UPDATE gym_schedules SET current_participants = current_participants + #{amount} WHERE id = #{id}")
  int updateParticipants(@Param("id") Integer id, @Param("amount") Integer amount);

  @Update("UPDATE gym_schedules SET status = #{status} WHERE id = #{id}")
  int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

  @Delete("DELETE FROM gym_schedules WHERE id = #{id}")
  int delete(Integer id);

  /**
   * 检查同一教练同一时间是否已有排班
   */
  Integer checkCoachConflict(@Param("coachId") Integer coachId,
                             @Param("scheduleDate") String scheduleDate,
                             @Param("startTime") String startTime,
                             @Param("endTime") String endTime,
                             @Param("excludeId") Integer excludeId);

  @Select("SELECT * FROM gym_schedules WHERE id = #{id}")
  Schedule selectById(Integer id);
}
