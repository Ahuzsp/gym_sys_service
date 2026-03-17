package com.gym.dto;

import lombok.Data;

@Data
public class BookingDTO {
  private Integer id;  // 预约ID（编辑时传入）
  private Integer userId;  // 会员ID
  private Integer scheduleId;  // 排期ID
  private Integer status;  // 状态：0-已取消 1-已预约 2-已完成 3-已爽约
  private String cancelReason;  // 取消原因
}
