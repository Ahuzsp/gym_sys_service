package com.gym.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.ScheduleRequestDto;
import com.gym.dto.ScheduleStatisticsDto;
import com.gym.entity.Course;
import com.gym.entity.Schedule;
import com.gym.entity.StaffUser;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.ScheduleMapper;
import com.gym.mapper.StaffMapper;
import com.gym.service.ScheduleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduleServiceImpl implements ScheduleService {

  @Autowired
  private ScheduleMapper scheduleMapper;

  @Autowired
  private CourseMapper courseMapper;

  @Autowired
  private StaffMapper staffMapper;

  private static final ObjectMapper objectMapper = new ObjectMapper();
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  @Override
  public ScheduleStatisticsDto getMonthStatistics(Integer year, Integer month) {
    // 查询每天的排班数量
    List<Map<String, Object>> dailyCounts = scheduleMapper.countByMonth(year, month);

    // 查询总排班数
    Integer totalCount = scheduleMapper.countByMonthTotal(year, month);

    // 构建每天排班数量的Map
    Map<Integer, Integer> dailyCountMap = new HashMap<>();
    dailyCounts.forEach(item -> {
      Integer day = (Integer) item.get("day");
      Integer count = ((Number) item.get("count")).intValue();
      dailyCountMap.put(day, count);
    });

    // 获取当月天数
    YearMonth yearMonth = YearMonth.of(year, month);
    int daysInMonth = yearMonth.lengthOfMonth();

    // 构建每天详细信息
    List<ScheduleStatisticsDto.DayScheduleInfo> dayDetails = new ArrayList<>();
    for (int day = 1; day <= daysInMonth; day++) {
      ScheduleStatisticsDto.DayScheduleInfo info = new ScheduleStatisticsDto.DayScheduleInfo();
      info.setDay(day);
      info.setCount(dailyCountMap.getOrDefault(day, 0));

      String dateStr = String.format("%04d-%02d-%02d", year, month, day);
      info.setDate(dateStr);

      LocalDate date = LocalDate.of(year, month, day);
      String[] weekDays = {"星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"};
      info.setWeekDay(weekDays[date.getDayOfWeek().getValue() % 7]);

      dayDetails.add(info);
    }

    // 构建返回结果
    ScheduleStatisticsDto statistics = new ScheduleStatisticsDto();
    statistics.setYear(year);
    statistics.setMonth(month);
    statistics.setDailyCounts(dailyCountMap);
    statistics.setTotalCount(totalCount);
    statistics.setDayDetails(dayDetails);

    return statistics;
  }

  @Override
  public List<Schedule> findByDate(String scheduleDate) {
    return scheduleMapper.findByDate(scheduleDate);
  }

  @Override
  public List<Schedule> findByDateWithConditions(Map<String, Object> params) {
    return scheduleMapper.findByDateWithConditions(params);
  }

  @Override
  public Schedule findById(Integer id) {
    return scheduleMapper.findDetailById(id);
  }

  @Override
  public Boolean save(ScheduleRequestDto request) {
    // 检查课程是否存在
    Course course = courseMapper.findById(request.getCourseId());
    if (course == null) {
      throw new RuntimeException("课程不存在");
    }

    // 检查教练是否存在
    StaffUser coach = staffMapper.findById(request.getCoachId());
    if (coach == null) {
      throw new RuntimeException("教练不存在");
    }

    // 检查教练时间冲突
    int conflictCount = scheduleMapper.checkCoachConflict(
        request.getCoachId(),
        request.getScheduleDate().toString(),
        request.getStartTime(),
        request.getEndTime(),
        null
    );
    if (conflictCount > 0) {
      throw new RuntimeException("该教练在该时间段已有排班");
    }

    // 创建排班
    Schedule schedule = new Schedule();
    BeanUtils.copyProperties(request, schedule);
    schedule.setCurrentParticipants(0);
    if (request.getStatus() == null) {
      schedule.setStatus(1); // 默认状态：待开始
    }
    schedule.setCreatedAt(LocalDateTime.now());
    schedule.setUpdatedAt(LocalDateTime.now());

    return scheduleMapper.insert(schedule) > 0;
  }

  @Override
  public Boolean update(ScheduleRequestDto request) {
    if (request.getId() == null) {
      throw new RuntimeException("排班ID不能为空");
    }

    // 检查排班是否存在
    Schedule existing = scheduleMapper.findById(request.getId());
    if (existing == null) {
      throw new RuntimeException("排班不存在");
    }

    // 检查课程是否存在
    Course course = courseMapper.findById(request.getCourseId());
    if (course == null) {
      throw new RuntimeException("课程不存在");
    }

    // 检查教练是否存在
    StaffUser coach = staffMapper.findById(request.getCoachId());
    if (coach == null) {
      throw new RuntimeException("教练不存在");
    }

    // 检查教练时间冲突（排除自己）
    int conflictCount = scheduleMapper.checkCoachConflict(
        request.getCoachId(),
        request.getScheduleDate().toString(),
        request.getStartTime(),
        request.getEndTime(),
        request.getId()
    );
    if (conflictCount > 0) {
      throw new RuntimeException("该教练在该时间段已有排班");
    }

    // 更新排班
    Schedule schedule = new Schedule();
    BeanUtils.copyProperties(request, schedule);
    schedule.setUpdatedAt(LocalDateTime.now());

    return scheduleMapper.update(schedule) > 0;
  }

  @Override
  public Boolean delete(Integer id) {
    Schedule schedule = scheduleMapper.findById(id);
    if (schedule == null) {
      throw new RuntimeException("排班不存在");
    }

    // 如果已有人报名，不能删除
    if (schedule.getCurrentParticipants() > 0) {
      throw new RuntimeException("该排班已有学员报名，不能删除");
    }

    return scheduleMapper.delete(id) > 0;
  }

  @Override
  public Boolean updateParticipants(Integer id, Integer amount) {
    Schedule schedule = scheduleMapper.findById(id);
    if (schedule == null) {
      throw new RuntimeException("排班不存在");
    }

    Integer newCount = schedule.getCurrentParticipants() + amount;

    // 检查是否超过最大人数
    if (amount > 0 && newCount > schedule.getMaxParticipants()) {
      throw new RuntimeException("报名人数已满");
    }

    // 检查是否小于0
    if (newCount < 0) {
      throw new RuntimeException("报名人数不能为负数");
    }

    return scheduleMapper.updateParticipants(id, amount) > 0;
  }

  @Override
  public Boolean updateStatus(Integer id, Integer status) {
    Schedule schedule = scheduleMapper.findById(id);
    if (schedule == null) {
      throw new RuntimeException("排班不存在");
    }

    return scheduleMapper.updateStatus(id, status) > 0;
  }
}
