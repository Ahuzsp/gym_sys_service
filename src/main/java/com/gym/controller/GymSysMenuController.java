package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.dto.GymSysMenuDto;
import com.gym.service.GymSysMenuService;
import com.gym.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gym/menu")
public class GymSysMenuController {

  @Autowired
  private GymSysMenuService gymSysMenuService;

  @GetMapping("/getSysNav")
  public CommonResult<List<GymSysMenuDto>> getSysNav() {
    try {
      // 1. 从 ThreadLocal 获取当前登录用户信息
      Map<String, Object> loginUser = ThreadLocalUtil.get();
      Integer roleType = (Integer) loginUser.get("roleType");
      if (roleType == null) {
        return CommonResult.failed("获取用户信息失败");
      }
      List<GymSysMenuDto> menuTree = gymSysMenuService.getUserMenuList(roleType);
      return CommonResult.success(menuTree);
    } catch (Exception e) {
      return CommonResult.failed("获取菜单失败：" + e.getMessage());
    }
  }

  @GetMapping("/getAllMenus")
  public CommonResult<List<GymSysMenuDto>> getAllMenus() {
    try {
      List<GymSysMenuDto> menuTree = gymSysMenuService.getAllMenus();
      return CommonResult.success(menuTree);
    } catch (Exception e) {
      return CommonResult.failed("获取菜单失败：" + e.getMessage());
    }
  }

  @PostMapping("/update")
  public CommonResult<Boolean> update(@RequestBody GymSysMenuDto gymSysMenuDto) {
    try {
      Boolean result = gymSysMenuService.update(gymSysMenuDto);
      return CommonResult.success(result);
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  // 新增菜单
  @PostMapping("/add")
  public CommonResult<Boolean> add(@RequestBody GymSysMenuDto gymSysMenuDto) {
    try {
      Boolean result = gymSysMenuService.add(gymSysMenuDto);
      return CommonResult.success(result);
    } catch (Exception e) {
      return CommonResult.failed("新增失败：" + e.getMessage());
    }
  }

  // 删除菜单
  @DeleteMapping("/delete/{id}")
  public CommonResult<Boolean> delete(@PathVariable Integer id) {
    try {
      Boolean result = gymSysMenuService.delete(id);
      return CommonResult.success(result);
    } catch (Exception e) {
      return CommonResult.failed("删除失败：" + e.getMessage());
    }
  }
}
