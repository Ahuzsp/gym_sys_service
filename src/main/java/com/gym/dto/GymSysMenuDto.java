package com.gym.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GymSysMenuDto {
  private Integer id;
  private Integer parentId;
  private String title;
  private String path;
  private String component;
  private String icon;
  private Integer sortOrder;
  private Integer isHidden;
  private String perms;

  // 前端交互使用的字段（List<Integer>）
  private List<Integer> authRoleIds;

  // 数据库字段映射（JSON字符串），前端不感知此字段
  @JsonIgnore
  private String authRoleIdsStr;

  // 子菜单集合，初始化为空列表防止前端空指针
  private List<GymSysMenuDto> children = new ArrayList<>();
}
