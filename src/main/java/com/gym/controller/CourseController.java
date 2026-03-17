package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.entity.Course;
import com.gym.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gym/course")
public class CourseController {

  @Autowired
  private CourseService courseService;

  /**
   * 根据ID查询课程
   */
  @GetMapping("/{id}")
  public CommonResult<Course> findById(@PathVariable Integer id) {
    try {
      Course course = courseService.findById(id);
      if (course == null) {
        return CommonResult.failed("课程不存在");
      }
      return CommonResult.success(course);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 查询所有课程
   */
  @GetMapping("/getAll")
  public CommonResult<List<Course>> findAll() {
    try {
      List<Course> courses = courseService.findAll();
      return CommonResult.success(courses);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 分页查询课程（带条件）
   */
  @PostMapping("/page")
  public CommonResult<Map<String, Object>> findWithConditions(@RequestBody(required = false) Map<String, Object> params) {
    try {
      if (params == null) {
        params = new HashMap<>();
      }
      Map<String, Object> result = courseService.findWithConditions(params);
      return CommonResult.success(result);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 保存或更新课程（共用接口）
   * 有id则更新，无id则新增
   */
  @PostMapping("/saveOrUpdate")
  public CommonResult<Boolean> saveOrUpdate(@RequestBody Course course) {
    try {
      Boolean result = courseService.saveOrUpdate(course);
      if (result) {
        return CommonResult.success(true, course.getId() != null ? "更新成功" : "新增成功");
      } else {
        return CommonResult.failed("操作失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  /**
   * 删除课程
   */
  @DeleteMapping("/{id}")
  public CommonResult<Boolean> delete(@PathVariable Integer id) {
    try {
      Boolean result = courseService.delete(id);
      if (result) {
        return CommonResult.success(true, "删除成功");
      } else {
        return CommonResult.failed("课程不存在或删除失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("删除失败：" + e.getMessage());
    }
  }
}
