package com.gym.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class User {
  private Integer id;
  private String username;
  private String phone;
  private Integer gender;  // 0-未知 1-男 2-女
  private BigDecimal balance;  // 余额
  private Integer points;  // 积分
  private String notes;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
