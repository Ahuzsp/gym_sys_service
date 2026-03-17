package com.gym.mapper;

import com.gym.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

public interface UserMapper {

  @Select("SELECT * FROM gym_users WHERE id = #{id}")
  User findById(Integer id);

  @Select("SELECT * FROM gym_users WHERE phone = #{phone}")
  User findByPhone(String phone);

  @Select("SELECT * FROM gym_users ORDER BY created_at DESC")
  List<User> findAll();

  /**
   * 根据条件查询会员列表（支持分页）
   */
  List<User> findWithConditions(@Param("params") Map<String, Object> params);

  /**
   * 统计符合条件的会员数量
   */
  Integer countWithConditions(@Param("params") Map<String, Object> params);

  @Insert("INSERT INTO gym_users (username, phone, gender, balance, points, notes, created_at, updated_at) " +
    "VALUES (#{username}, #{phone}, #{gender}, #{balance}, #{points}, #{notes}, #{createdAt}, #{updatedAt})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(User user);

  @Update("UPDATE gym_users SET username=#{username}, phone=#{phone}, gender=#{gender}, " +
    "balance=#{balance}, points=#{points}, notes=#{notes}, updated_at=#{updatedAt} WHERE id=#{id}")
  int update(User user);

  @Update("UPDATE gym_users SET balance = balance + #{amount} WHERE id = #{id}")
  int updateBalance(@Param("id") Integer id, @Param("amount") java.math.BigDecimal amount);

  @Update("UPDATE gym_users SET points = points + #{amount} WHERE id = #{id}")
  int updatePoints(@Param("id") Integer id, @Param("amount") Integer amount);

  @Delete("DELETE FROM gym_users WHERE id = #{id}")
  int delete(Integer id);
}
