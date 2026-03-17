package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.dto.RegisterDto;
import com.gym.entity.StaffUser;
import com.gym.entity.StaffRole;
import com.gym.service.StaffService;
import com.gym.utils.CryptoUtil;
import com.gym.utils.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/gym/staff")
public class StaffController {
  @Autowired
  StaffService staffService;
  @Autowired
  private StringRedisTemplate stringRedisTemplate;
  // 注册用户
  @PostMapping("/register")
  public CommonResult<StaffUser> register(@RequestBody RegisterDto registerDTO) {
    try {
      StaffUser user = staffService.register(registerDTO);
      if (user == null) {
        return CommonResult.failed("注册失败");
      }
      return CommonResult.success(user);
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  // 登录
  @PostMapping("/login")
  public CommonResult<Map<String, Object>> login(@RequestBody Map<String, String> loginMap) {
    String username = loginMap.get("username");
    String password = loginMap.get("password");
    StaffUser staffUser = staffService.findByName(username);
    if (staffUser == null) {
      return CommonResult.failed("用户不存在");
    }
    String hashPassword = staffUser.getPassword();
    if (!CryptoUtil.verifyPassword(password, hashPassword)) {
      return CommonResult.failed("密码错误");
    }
    // 调用JwtUtil生成token
    String token = JwtUtil.generateToken(Map.of("username", username, "id", staffUser.getId(), "roleType", staffUser.getRoleType()));
    // 清除之前的redisToken
    stringRedisTemplate.opsForValue().getOperations().delete("loginToken");
    // 更新最后登录时间
    staffService.updateLoginTime(staffUser.getId());
    // 将token存到redis
    stringRedisTemplate.opsForValue().set("loginToken", token, 1, TimeUnit.DAYS);
    // 返回token和userInfo
    Map<String, Object> result = Map.of(
      "token", token,
      "userInfo", staffUser
    );
    return CommonResult.success(result);
  }

  // 获取所有员工类型
  @GetMapping("/getAllStaffTypes")
  public CommonResult<List<StaffRole>> getAllStaffTypes() {
    try {
      List<StaffRole> staffTypes = staffService.selectAll();
      return CommonResult.success(staffTypes);
    } catch (Exception e) {
      return CommonResult.failed("获取员工类型失败：" + e.getMessage());
    }
  }

  // 获取所有员工列表（带分页和条件查询）
  @PostMapping("/getAllStaffs")
  public CommonResult<Map<String, Object>> getAllStaffs(@RequestBody(required = false) Map<String, Object> params) {
    try {
      if (params == null) {
        params = new HashMap<>();
      }
      Map<String, Object> result = staffService.selectStaffsWithConditions(params);
      return CommonResult.success(result);
    } catch (Exception e) {
      return CommonResult.failed("获取员工列表失败：" + e.getMessage());
    }
  }


  // 编辑员工信息
  @PostMapping("/addOrUpdate")
  public CommonResult<Boolean> addOrUpdateStaff(@RequestBody StaffUser staffUser) {
    try {
      Boolean isSuccess = staffService.addOrUpdateStaff(staffUser);
      return CommonResult.success(isSuccess);
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  // 删除员工
  @DeleteMapping("/delete/{id}")
  public CommonResult<Boolean> deleteStaff(@PathVariable Integer id) {
    try {
      Boolean isSuccess = staffService.deleteStaff(id);
      return CommonResult.success(isSuccess);
    } catch (Exception e) {
      return CommonResult.failed("删除员工失败：" + e.getMessage());
    }
  }
}
