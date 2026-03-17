package com.gym.service;

import com.gym.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface UserService {

  User findById(Integer id);

  User findByPhone(String phone);

  List<User> findAll();

  Map<String, Object> findWithConditions(Map<String, Object> params);

  Boolean saveOrUpdate(User user);

  Boolean delete(Integer id);

  /**
   * 更新余额
   * @param id 用户ID
   * @param amount 变动金额（正数表示增加，负数表示减少）
   * @return 是否成功
   */
  Boolean updateBalance(Integer id, BigDecimal amount);

  /**
   * 更新积分
   * @param id 用户ID
   * @param amount 变动积分（正数表示增加，负数表示减少）
   * @return 是否成功
   */
  Boolean updatePoints(Integer id, Integer amount);
}
