package com.gym.service;

import com.gym.entity.Course;
import java.util.List;
import java.util.Map;

public interface CourseService {

  Course findById(Integer id);

  List<Course> findAll();

  Map<String, Object> findWithConditions(Map<String, Object> params);

  Boolean saveOrUpdate(Course course);

  Boolean delete(Integer id);
}
