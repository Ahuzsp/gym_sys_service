package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.dto.ScheduleRequestDto;
import com.gym.dto.ScheduleStatisticsDto;
import com.gym.entity.Schedule;
import com.gym.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gym/schedule")
public class ScheduleController {

  @Autowired
  private ScheduleService scheduleService;

  /**
   * 获取某月排班统计
   * @param year 年份
   * @param month 月份
   * @return 统计信息
   */
  @GetMapping("/statistics")
  public CommonResult<ScheduleStatisticsDto> getMonthStatistics(
      @RequestParam Integer year,
      @RequestParam Integer month) {
    try {
      ScheduleStatisticsDto statistics = scheduleService.getMonthStatistics(year, month);
      return CommonResult.success(statistics);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 获取某一天的所有排班
   * @param date 日期（yyyy-MM-dd）
   * @return 排班列表
   */
  @GetMapping("/date/{date}")
  public CommonResult<List<Schedule>> findByDate(@PathVariable String date) {
    try {
      List<Schedule> schedules = scheduleService.findByDate(date);
      return CommonResult.success(schedules);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 获取某一天的排班（带条件过滤）
   */
  @PostMapping("/date")
  public CommonResult<List<Schedule>> findByDateWithConditions(@RequestBody(required = false) Map<String, Object> params) {
    try {
      if (params == null) {
        params = new HashMap<>();
      }
      List<Schedule> schedules = scheduleService.findByDateWithConditions(params);
      return CommonResult.success(schedules);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 根据ID查询排班详情
   */
  @GetMapping("/{id}")
  public CommonResult<Schedule> findById(@PathVariable Integer id) {
    try {
      Schedule schedule = scheduleService.findById(id);
      if (schedule == null) {
        return CommonResult.failed("排班不存在");
      }
      return CommonResult.success(schedule);
    } catch (Exception e) {
      return CommonResult.failed("查询失败：" + e.getMessage());
    }
  }

  /**
   * 新增排班
   */
  @PostMapping("/save")
  public CommonResult<Boolean> save(@RequestBody ScheduleRequestDto request) {
    try {
      Boolean result = scheduleService.save(request);
      if (result) {
        return CommonResult.success(true, "新增成功");
      } else {
        return CommonResult.failed("新增失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("新增失败：" + e.getMessage());
    }
  }

  /**
   * 更新排班
   */
  @PostMapping("/update")
  public CommonResult<Boolean> update(@RequestBody ScheduleRequestDto request) {
    try {
      Boolean result = scheduleService.update(request);
      if (result) {
        return CommonResult.success(true, "更新成功");
      } else {
        return CommonResult.failed("更新失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("更新失败：" + e.getMessage());
    }
  }

  /**
   * 删除排班
   */
  @DeleteMapping("/{id}")
  public CommonResult<Boolean> delete(@PathVariable Integer id) {
    try {
      Boolean result = scheduleService.delete(id);
      if (result) {
        return CommonResult.success(true, "删除成功");
      } else {
        return CommonResult.failed("删除失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("删除失败：" + e.getMessage());
    }
  }

  /**
   * 更新参与人数
   * @param params 包含 id 和 amount
   */
  @PostMapping("/updateParticipants")
  public CommonResult<Boolean> updateParticipants(@RequestBody Map<String, Object> params) {
    try {
      Integer id = (Integer) params.get("id");
      Integer amount = (Integer) params.get("amount");
      Boolean result = scheduleService.updateParticipants(id, amount);
      if (result) {
        String message = amount > 0 ? "报名成功" : "取消报名成功";
        return CommonResult.success(true, message);
      } else {
        return CommonResult.failed("操作失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("操作失败：" + e.getMessage());
    }
  }

  /**
   * 更新排班状态
   */
  @PostMapping("/updateStatus")
  public CommonResult<Boolean> updateStatus(@RequestBody Map<String, Object> params) {
    try {
      Integer id = (Integer) params.get("id");
      Integer status = (Integer) params.get("status");
      Boolean result = scheduleService.updateStatus(id, status);
      if (result) {
        return CommonResult.success(true, "状态更新成功");
      } else {
        return CommonResult.failed("状态更新失败");
      }
    } catch (Exception e) {
      return CommonResult.failed("状态更新失败：" + e.getMessage());
    }
  }
}
