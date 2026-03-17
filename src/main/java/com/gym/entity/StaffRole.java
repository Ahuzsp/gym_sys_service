package com.gym.entity;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StaffRole {
  private int id;
  private String roleName;
  private Integer roleType;
  private LocalDateTime createdAt;
}
