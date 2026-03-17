package com.gym.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Booking {
  private Integer id;
  private Integer userId;  // 会员ID
  private Integer scheduleId;  // 排期ID
  private Integer status;  // 状态：0-已取消 1-已预约 2-已完成 3-已爽约
  private String cancelReason;  // 取消原因
  private LocalDateTime createdAt;  // 预约时间
  private LocalDateTime updatedAt;  // 更新时间
  private LocalDateTime cancelTime;  // 取消时间

  // 关联对象（用于返回完整信息）
  private User user;  // 会员信息
  private Schedule schedule;  // 排期信息（包含课程和教练）
}
