package com.gym.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class StaffUser {
  private Integer id;
  private String username;
  @JsonIgnore
  private String password;
  private String realName;
  private String avatar;
  private Integer roleType;
  private String introduction;

  // 数据库字段（JSON 字符串）
  @JsonIgnore
  private String tagsStr;

  // 前端交互字段（List<String>）
  private List<String> tags = new ArrayList<>();

  private Integer status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
