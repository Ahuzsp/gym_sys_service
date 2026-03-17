package com.gym.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 排班请求DTO
 */
@Data
public class ScheduleRequestDto {
  private Integer id;  // 排班ID（更新时需要）
  private Integer courseId;  // 课程ID
  private LocalDate scheduleDate;  // 排班日期
  private String startTime;  // 开始时间（格式：HH:mm）
  private String endTime;  // 结束时间（格式：HH:mm）
  private Integer coachId;  // 教练ID
  private Integer maxParticipants;  // 最大参与人数
  private Integer status;  // 状态：0-已取消 1-待开始 2-进行中 3-已结束
}
