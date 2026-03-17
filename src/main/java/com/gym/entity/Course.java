package com.gym.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Course {
  private Integer id;
  private String name;
  private String coverUrl;
  private Integer duration;  // 时长（分钟）
  private Integer calories;  // 预计消耗卡路里
  private String description;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
