package com.gym.service.impl;

import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

  @Autowired
  private UserMapper userMapper;

  @Override
  public User findById(Integer id) {
    return userMapper.findById(id);
  }

  @Override
  public User findByPhone(String phone) {
    return userMapper.findByPhone(phone);
  }

  @Override
  public List<User> findAll() {
    return userMapper.findAll();
  }

  @Override
  public Map<String, Object> findWithConditions(Map<String, Object> params) {
    // 获取分页参数
    Integer pageNo = params.get("pageNo") != null ? (Integer) params.get("pageNo") : 1;
    Integer pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : 10;

    // 计算偏移量
    Integer offset = (pageNo - 1) * pageSize;

    // 设置偏移量和页大小到参数中
    params.put("offset", offset);
    params.put("pageSize", pageSize);

    // 查询数据
    List<User> users = userMapper.findWithConditions(params);

    // 查询总数
    Map<String, Object> countParams = new HashMap<>(params);
    countParams.remove("pageNo");
    countParams.remove("pageSize");
    countParams.remove("offset");
    Integer total = userMapper.countWithConditions(countParams);

    // 计算总页数
    Integer totalPages = (total + pageSize - 1) / pageSize;

    // 返回结果
    Map<String, Object> result = new HashMap<>();
    result.put("list", users);
    result.put("total", total);
    result.put("pageNo", pageNo);
    result.put("pageSize", pageSize);
    result.put("totalPages", totalPages);

    return result;
  }

  @Override
  public Boolean saveOrUpdate(User user) {
    if (user.getId() != null) {
      // 更新
      user.setUpdatedAt(LocalDateTime.now());
      return userMapper.update(user) > 0;
    } else {
      // 新增：检查手机号是否已存在
      User existingUser = userMapper.findByPhone(user.getPhone());
      if (existingUser != null) {
        throw new RuntimeException("手机号已存在");
      }
      user.setCreatedAt(LocalDateTime.now());
      user.setUpdatedAt(LocalDateTime.now());
      return userMapper.insert(user) > 0;
    }
  }

  @Override
  public Boolean delete(Integer id) {
    return userMapper.delete(id) > 0;
  }

  @Override
  public Boolean updateBalance(Integer id, BigDecimal amount) {
    User user = userMapper.findById(id);
    if (user == null) {
      throw new RuntimeException("用户不存在");
    }
    BigDecimal newBalance = user.getBalance().add(amount);
    if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
      throw new RuntimeException("余额不足");
    }
    return userMapper.updateBalance(id, amount) > 0;
  }

  @Override
  public Boolean updatePoints(Integer id, Integer amount) {
    User user = userMapper.findById(id);
    if (user == null) {
      throw new RuntimeException("用户不存在");
    }
    Integer newPoints = user.getPoints() + amount;
    if (newPoints < 0) {
      throw new RuntimeException("积分不足");
    }
    return userMapper.updatePoints(id, amount) > 0;
  }
}
