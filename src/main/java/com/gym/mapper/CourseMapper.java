package com.gym.mapper;

import com.gym.entity.Course;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface CourseMapper {

  @Select("SELECT * FROM gym_courses WHERE id = #{id}")
  Course findById(Integer id);

  @Select("SELECT * FROM gym_courses ORDER BY created_at DESC")
  List<Course> findAll();

  /**
   * 根据条件查询课程列表（支持分页）
   */
  List<Course> findWithConditions(@Param("params") Map<String, Object> params);

  /**
   * 统计符合条件的课程数量
   */
  Integer countWithConditions(@Param("params") Map<String, Object> params);

  @Insert("INSERT INTO gym_courses (name, cover_url, duration, calories, description, created_at, updated_at) " +
    "VALUES (#{name}, #{coverUrl}, #{duration}, #{calories}, #{description}, #{createdAt}, #{updatedAt})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(Course course);

  @Update("UPDATE gym_courses SET name=#{name}, cover_url=#{coverUrl}, duration=#{duration}, " +
    "calories=#{calories}, description=#{description}, updated_at=#{updatedAt} WHERE id=#{id}")
  int update(Course course);

  @Delete("DELETE FROM gym_courses WHERE id = #{id}")
  int delete(Integer id);
}
