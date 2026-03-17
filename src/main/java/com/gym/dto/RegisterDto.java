package com.gym.dto;

import lombok.Getter;

@Getter
public class RegisterDto {
  private String username;
  private String realName;
  private String password;
  private Integer roleType;
}
