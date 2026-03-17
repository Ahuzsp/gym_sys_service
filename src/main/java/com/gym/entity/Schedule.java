package com.gym.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Schedule {
  private Integer id;
  private Integer courseId;  // 课程ID
  private LocalDate scheduleDate;  // 排班日期
  private String startTime;  // 开始时间（格式：HH:mm）
  private String endTime;  // 结束时间（格式：HH:mm）
  private Integer coachId;  // 教练ID（关联gym_staffs）
  private Integer maxParticipants;  // 最大参与人数
  private Integer currentParticipants;  // 当前参与人数
  private Integer status;  // 状态：0-已取消 1-待开始 2-进行中 3-已结束
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  // 关联对象（用于返回完整信息）
  private Course course;  // 课程信息
  private StaffUser coach;  // 教练信息
}
