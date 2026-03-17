package com.gym.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.GymSysMenuDto;
import com.gym.mapper.GymSysMenuMapper;
import com.gym.service.GymSysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GymSysMenuServiceImpl implements GymSysMenuService {
  @Autowired
  GymSysMenuMapper gymSysMenuMapper;

  private static final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public List<GymSysMenuDto> getUserMenuList(Integer roleType) {
    List<GymSysMenuDto> allMenus;
    allMenus = gymSysMenuMapper.selectMenusByRoleKey(roleType);
    // 转换 authRoleIdsStr -> authRoleIds (JSON字符串转List)
    convertAuthRoleIds(allMenus);
    // 2. 将扁平列表转换为树形结构
    // 找到所有一级菜单 (parent_id = 0)
    // 再次确保排序

    return allMenus.stream()
      .filter(menu -> menu.getParentId() == 0)
      .peek(menu -> menu.setChildren(getChildren(menu, allMenus)))
      .sorted(Comparator.comparingInt(GymSysMenuDto::getSortOrder)) // 再次确保排序
      .collect(Collectors.toList());
  }

  @Override
  public List<GymSysMenuDto> getAllMenus() {
    List<GymSysMenuDto> allMenus = gymSysMenuMapper.selectAllMenus();
    // 转换 authRoleIdsStr -> authRoleIds (JSON字符串转List)
    convertAuthRoleIds(allMenus);
    return allMenus.stream()
      .filter(menu -> menu.getParentId() == 0)
      .peek(menu -> menu.setChildren(getChildren(menu, allMenus)))
      .sorted(Comparator.comparingInt(GymSysMenuDto::getSortOrder)) // 再次确保排序
      .collect(Collectors.toList());
  }

  /**
   * 将数据库的 JSON 字符串转换为 List<Integer>
   */
  private void convertAuthRoleIds(List<GymSysMenuDto> menus) {
    menus.forEach(menu -> {
      String jsonStr = menu.getAuthRoleIdsStr();
      if (jsonStr != null && !jsonStr.isEmpty()) {
        try {
          List<Integer> roleIds = objectMapper.readValue(jsonStr, new TypeReference<List<Integer>>() {});
          menu.setAuthRoleIds(roleIds);
        } catch (Exception e) {
          menu.setAuthRoleIds(new ArrayList<>());
        }
      } else {
        menu.setAuthRoleIds(new ArrayList<>());
      }
    });
  }

  public List<GymSysMenuDto> getChildren(GymSysMenuDto root, List<GymSysMenuDto> allMenus) {
    // 递归查找子菜单的子菜单
    return allMenus.stream()
      .filter(menu -> menu.getParentId().equals(root.getId()))
      .peek(menu -> {
        // 递归查找子菜单的子菜单
        menu.setChildren(getChildren(menu, allMenus));
      })
      .sorted(Comparator.comparingInt(GymSysMenuDto::getSortOrder))
      .collect(Collectors.toList());
  }

  @Override
  public Boolean update(GymSysMenuDto gymSysMenuDto) {
    // 先更新updated_at
    gymSysMenuMapper.setUpdatedAt(gymSysMenuDto.getId(), LocalDateTime.now());
    // 转换 authRoleIds -> authRoleIdsStr (List转JSON字符串)
    convertAuthRoleIdsToJson(gymSysMenuDto);
    return gymSysMenuMapper.update(gymSysMenuDto);
  }

  @Override
  public Boolean add(GymSysMenuDto gymSysMenuDto) {
    // 转换 authRoleIds -> authRoleIdsStr (List转JSON字符串)
    convertAuthRoleIdsToJson(gymSysMenuDto);
    return gymSysMenuMapper.add(gymSysMenuDto);
  }

  /**
   * 将 List<Integer> 转换为 JSON 字符串
   */
  private void convertAuthRoleIdsToJson(GymSysMenuDto menu) {
    List<Integer> roleIds = menu.getAuthRoleIds();
    if (roleIds != null && !roleIds.isEmpty()) {
      try {
        String jsonStr = objectMapper.writeValueAsString(roleIds);
        menu.setAuthRoleIdsStr(jsonStr);
      } catch (Exception e) {
        menu.setAuthRoleIdsStr("[]");
      }
    } else {
      menu.setAuthRoleIdsStr("[]");
    }
  }

  @Override
  public Boolean delete(Integer id) {
    return gymSysMenuMapper.delete(id);
  }
}
