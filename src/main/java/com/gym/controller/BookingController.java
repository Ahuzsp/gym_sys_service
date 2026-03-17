package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.dto.BookingDTO;
import com.gym.entity.Booking;
import com.gym.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gym/bookings")
@CrossOrigin
public class BookingController {

  @Autowired
  private BookingService bookingService;

  /**
   * 分页查询预约记录
   */
  @PostMapping("/list")
  public CommonResult<Map<String, Object>> getBookings(@RequestBody(required = false) Map<String, Object> params) {
    if (params == null) {
      params = new HashMap<>();
    }

    Integer userId = (Integer) params.get("userId");
    String startTime = (String) params.get("startTime");
      String endTime = (String) params.get("endTime");
    Integer status = (Integer) params.get("status");
    Integer pageNo = (Integer) params.get("pageNo");
    Integer pageSize = (Integer) params.get("pageSize");

    if (pageNo == null) {
      pageNo = 1;
    }
    if (pageSize == null) {
      pageSize = 10;
    }

    List<Booking> bookings = bookingService.getBookingsByPage(userId, startTime, endTime, status, pageNo, pageSize);
    int total = bookingService.countBookings(userId, startTime, endTime, status);

    Map<String, Object> result = new HashMap<>();
    result.put("list", bookings);
    result.put("total", total);
    result.put("pageNo", pageNo);
    result.put("pageSize", pageSize);

    return CommonResult.success(result);
  }

  /**
   * 根据ID查询预约
   */
  @GetMapping("/{id}")
  public CommonResult<Booking> getBookingById(@PathVariable Integer id) {
    Booking booking = bookingService.getBookingById(id);
    if (booking == null) {
      return CommonResult.failed("预约记录不存在");
    }
    return CommonResult.success(booking);
  }

  /**
   * 新增或更新预约
   */
  @PostMapping("/addOrUpdateBooking")
  public CommonResult<Booking> addOrUpdateBooking(@RequestBody BookingDTO bookingDTO) {
    if (bookingDTO == null) {
      return CommonResult.failed("参数不能为空");
    }

    if (bookingDTO.getUserId() == null) {
      return CommonResult.failed("会员ID不能为空");
    }
    if (bookingDTO.getScheduleId() == null) {
      return CommonResult.failed("排期ID不能为空");
    }

    try {
      Booking booking = bookingService.addOrUpdateBooking(bookingDTO);
      return CommonResult.success(booking);
    } catch (RuntimeException e) {
      return CommonResult.failed(e.getMessage());
    }
  }

  /**
   * 取消预约
   */
  @PutMapping("/{id}/cancel")
  public CommonResult<Booking> cancelBooking(
      @PathVariable Integer id,
      @RequestBody(required = false) Map<String, String> params) {

    String cancelReason = params != null ? params.get("cancelReason") : null;

    try {
      Booking booking = bookingService.cancelBooking(id, cancelReason);
      return CommonResult.success(booking);
    } catch (RuntimeException e) {
      return CommonResult.failed(e.getMessage());
    }
  }

  /**
   * 删除预约
   */
  @DeleteMapping("/{id}")
  public CommonResult<String> deleteBooking(@PathVariable Integer id) {
    try {
      int result = bookingService.deleteBooking(id);
      if (result > 0) {
        return CommonResult.success("删除成功");
      } else {
        return CommonResult.failed("删除失败");
      }
    } catch (RuntimeException e) {
      return CommonResult.failed(e.getMessage());
    }
  }
}
