package com.gym.service;

import com.gym.dto.ScheduleRequestDto;
import com.gym.dto.ScheduleStatisticsDto;
import com.gym.entity.Schedule;

import java.util.List;
import java.util.Map;

public interface ScheduleService {

  /**
   * 获取某月排班统计
   * @param year 年份
   * @param month 月份
   * @return 统计信息（每天排班数量）
   */
  ScheduleStatisticsDto getMonthStatistics(Integer year, Integer month);

  /**
   * 获取某一天的所有排班
   * @param scheduleDate 日期（yyyy-MM-dd）
   * @return 排班列表
   */
  List<Schedule> findByDate(String scheduleDate);

  /**
   * 获取某一天的排班（带条件过滤）
   * @param params 查询参数
   * @return 排班列表
   */
  List<Schedule> findByDateWithConditions(Map<String, Object> params);

  /**
   * 根据ID查询排班详情
   * @param id 排班ID
   * @return 排班详情
   */
  Schedule findById(Integer id);

  /**
   * 新增排班
   * @param request 排班请求
   * @return 是否成功
   */
  Boolean save(ScheduleRequestDto request);

  /**
   * 更新排班
   * @param request 排班请求
   * @return 是否成功
   */
  Boolean update(ScheduleRequestDto request);

  /**
   * 删除排班
   * @param id 排班ID
   * @return 是否成功
   */
  Boolean delete(Integer id);

  /**
   * 更新参与人数
   * @param id 排班ID
   * @param amount 变动人数（正数表示增加，负数表示减少）
   * @return 是否成功
   */
  Boolean updateParticipants(Integer id, Integer amount);

  /**
   * 更新排班状态
   * @param id 排班ID
   * @param status 状态
   * @return 是否成功
   */
  Boolean updateStatus(Integer id, Integer status);
}
