package com.gym.service;

import com.gym.dto.GymSysMenuDto;

import java.util.List;

public interface GymSysMenuService {
  List<GymSysMenuDto> getUserMenuList(Integer roleType);
  List<GymSysMenuDto> getAllMenus();
  Boolean update(GymSysMenuDto gymSysMenuDto);
  Boolean add(GymSysMenuDto gymSysMenuDto);
  Boolean delete(Integer id);
}
