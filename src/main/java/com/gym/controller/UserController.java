package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.entity.User;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gym/user")
public class UserController {

  @Autowired
  private UserService userService;

  /**
   * 根据ID查询会员
   */
  @GetMapping("/{id}")
  public CommonResult<User> findById(@PathVariable Integer id) {
    try {
      User user = userService.findById(id);
      if (user == null) {
        return CommonResult.failed("会员不存在");
      }
      return CommonResult.success(user);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 根据手机号查询会员
   */
  @GetMapping("/findByPhone/{phone}")
  public CommonResult<User> findByPhone(@PathVariable String phone) {
    try {
      User user = userService.findByPhone(phone);
      if (user == null) {
        return CommonResult.failed("会员不存在");
      }
      return CommonResult.success(user);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 查询所有会员
   */
  @GetMapping("/getAll")
  public CommonResult<List<User>> findAll() {
    try {
      List<User> users = userService.findAll();
      return CommonResult.success(users);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 分页查询会员（带条件）
   */
  @PostMapping("/page")
  public CommonResult<Map<String, Object>> findWithConditions(@RequestBody(required = false) Map<String, Object> params) {
    try {
      if (params == null) {
        params = new HashMap<>();
      }
      Map<String, Object> result = userService.findWithConditions(params);
      return CommonResult.success(result);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 保存或更新会员（共用接口）
   * 有id则更新，无id则新增
   */
  @PostMapping("/saveOrUpdate")
  public CommonResult<Boolean> saveOrUpdate(@RequestBody User user) {
    try {
      Boolean result = userService.saveOrUpdate(user);
      if (result) {
        return CommonResult.success(true, user.getId() != null ? "更新成功" : "新增成功");
      } else {
        return CommonResult.failed("操作失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  /**
   * 删除会员
   */
  @DeleteMapping("/{id}")
  public CommonResult<Boolean> delete(@PathVariable Integer id) {
    try {
      Boolean result = userService.delete(id);
      if (result) {
        return CommonResult.success(true, "删除成功");
      } else {
        return CommonResult.failed("会员不存在或删除失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("删除失败：" + e.getMessage());
    }
  }

  /**
   * 更新余额
   * @param id 用户ID
   * @param amount 变动金额（正数表示增加，负数表示减少）
   */
  @PostMapping("/updateBalance")
  public CommonResult<Boolean> updateBalance(@RequestBody Map<String, Object> params) {
    try {
      Integer id = (Integer) params.get("id");
      BigDecimal amount = new BigDecimal(params.get("amount").toString());
      Boolean result = userService.updateBalance(id, amount);
      if (result) {
        String message = amount.compareTo(BigDecimal.ZERO) > 0 ? "充值成功" : "扣款成功";
        return CommonResult.success(true, message);
      } else {
        return CommonResult.failed("操作失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  /**
   * 更新积分
   * @param id 用户ID
   * @param amount 变动积分（正数表示增加，负数表示减少）
   */
  @PostMapping("/updatePoints")
  public CommonResult<Boolean> updatePoints(@RequestBody Map<String, Object> params) {
    try {
      Integer id = (Integer) params.get("id");
      Integer amount = (Integer) params.get("amount");
      Boolean result = userService.updatePoints(id, amount);
      if (result) {
        String message = amount > 0 ? "积分增加成功" : "积分扣除成功";
        return CommonResult.success(true, message);
      } else {
        return CommonResult.failed("操作失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }
}
