package com.gym.service.impl;

import com.gym.entity.Course;
import com.gym.mapper.CourseMapper;
import com.gym.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CourseServiceImpl implements CourseService {

  @Autowired
  private CourseMapper courseMapper;

  @Override
  public Course findById(Integer id) {
    return courseMapper.findById(id);
  }

  @Override
  public List<Course> findAll() {
    return courseMapper.findAll();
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
    List<Course> courses = courseMapper.findWithConditions(params);

    // 查询总数
    Map<String, Object> countParams = new HashMap<>(params);
    countParams.remove("pageNo");
    countParams.remove("pageSize");
    countParams.remove("offset");
    Integer total = courseMapper.countWithConditions(countParams);

    // 计算总页数
    Integer totalPages = (total + pageSize - 1) / pageSize;

    // 返回结果
    Map<String, Object> result = new HashMap<>();
    result.put("list", courses);
    result.put("total", total);
    result.put("pageNo", pageNo);
    result.put("pageSize", pageSize);
    result.put("totalPages", totalPages);

    return result;
  }

  @Override
  public Boolean saveOrUpdate(Course course) {
    if (course.getId() != null) {
      // 更新
      course.setUpdatedAt(LocalDateTime.now());
      return courseMapper.update(course) > 0;
    } else {
      // 新增
      course.setCreatedAt(LocalDateTime.now());
      course.setUpdatedAt(LocalDateTime.now());
      return courseMapper.insert(course) > 0;
    }
  }

  @Override
  public Boolean delete(Integer id) {
    return courseMapper.delete(id) > 0;
  }
}
