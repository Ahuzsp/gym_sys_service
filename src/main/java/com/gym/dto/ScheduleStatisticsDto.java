package com.gym.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 某月排班统计DTO
 */
@Data
public class ScheduleStatisticsDto {
  private Integer year;  // 年份
  private Integer month;  // 月份
  private Map<Integer, Integer> dailyCounts;  // 每天排班数量（key:日期，value:数量）
  private Integer totalCount;  // 当月总排班数
  private List<DayScheduleInfo> dayDetails;  // 每天的详细信息

  /**
   * 每天排班信息
   */
  @Data
  public static class DayScheduleInfo {
    private Integer day;  // 日期（1-31）
    private Integer count;  // 当天排班数量
    private String date;  // 完整日期（yyyy-MM-dd）
    private String weekDay;  // 星期几
  }
}
