package com.gym.mapper;

import com.gym.dto.GymSysMenuDto;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;

import java.util.List;

public interface GymSysMenuMapper {
  /**
   * 根据角色标识查询该角色拥有的菜单
   * 使用 JSON_CONTAINS 查询 auth_role_ids 数组中包含当前 roleType 的菜单
   * 注意：JSON_CONTAINS 的两个参数都需要是 JSON 类型
   */
  @Select("SELECT id, parent_id, title, path, component, icon, sort_order, is_hidden, perms, auth_role_ids as authRoleIdsStr " +
    "FROM gym_sys_menus " +
    "WHERE JSON_CONTAINS(auth_role_ids, CAST(#{roleType} AS JSON)) " +
    "AND is_hidden = 0 " +
    "ORDER BY sort_order ASC")
  List<GymSysMenuDto> selectMenusByRoleKey(@Param("roleType") Integer roleType);

  // 补充：如果你希望 ADMIN 看到所有菜单而不受关联表限制，可以多写一个 findAll
  @Select("SELECT id, parent_id, title, path, component, icon, sort_order, is_hidden, perms, auth_role_ids as authRoleIdsStr FROM gym_sys_menus ORDER BY sort_order ASC")
  List<GymSysMenuDto> selectAllMenus();

  @Update("UPDATE gym_sys_menus SET updated_at = #{updatedAt} WHERE id = #{id}")
  void setUpdatedAt(Integer id, LocalDateTime updatedAt);

  @Update("UPDATE gym_sys_menus SET title = #{title}, path = #{path}, component = #{component}, icon = #{icon}, sort_order = #{sortOrder}, is_hidden = #{isHidden}, perms = #{perms}, auth_role_ids = #{authRoleIdsStr, jdbcType=VARCHAR} WHERE id = #{id}")
  Boolean update(GymSysMenuDto gymSysMenuDto);

  @Insert("INSERT INTO gym_sys_menus (parent_id, title, path, component, icon, sort_order, is_hidden, perms, auth_role_ids) VALUES (#{parentId}, #{title}, #{path}, #{component}, #{icon}, #{sortOrder}, #{isHidden}, #{perms}, #{authRoleIdsStr, jdbcType=VARCHAR})")
  Boolean add(GymSysMenuDto gymSysMenuDto);

  @Delete("DELETE FROM gym_sys_menus WHERE id = #{id}")
  Boolean delete(Integer id);
}
