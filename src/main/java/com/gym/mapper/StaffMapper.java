package com.gym.mapper;

import com.gym.entity.StaffUser;
import com.gym.entity.StaffRole;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

public interface StaffMapper {

  void register(StaffUser staffUser);

  @Select("SELECT * from gym_staffs where username=#{username}")
  StaffUser findByName(String username);

  @Select("SELECT * from gym_staffs where id=#{id}")
  StaffUser findById(Integer id);

  @Update("update gym_staffs set updated_at=now() where id=#{id}")
  void updateLoginTime(Integer id);

  @Select("SELECT * from gym_sys_roles")
  List<StaffRole> selectAll();

  @Select("SELECT * from gym_staffs")
  List<StaffUser> selectAllStaffs();

  /**
   * 根据条件查询员工列表
   * @param params 查询参数：keywords, roleType, status, tags, pageNo, pageSize, offset
   */
  List<StaffUser> selectStaffsWithConditions(@Param("params") Map<String, Object> params);

  /**
   * 统计符合条件的员工数量
   * @param params 查询参数：keywords, roleType, status, tags
   */
  Integer countStaffsWithConditions(@Param("params") Map<String, Object> params);

  @Insert("insert into gym_staffs (username, password, real_name, avatar, role_type, introduction, tags, status) values (#{username}, #{password}, #{realName}, #{avatar}, #{roleType}, #{introduction}, #{tagsStr, jdbcType=VARCHAR}, #{status})")
  Boolean addStaff(StaffUser staffUser);

  @Update("update gym_staffs set username=#{username}, real_name=#{realName}, avatar=#{avatar}, role_type=#{roleType}, introduction=#{introduction}, tags=#{tagsStr, jdbcType=VARCHAR}, status=#{status} where id=#{id}")
  Boolean updateStaff(StaffUser staffUser);

  @Delete("delete from gym_staffs where id=#{id}")
  Boolean deleteStaff(Integer id);
}
