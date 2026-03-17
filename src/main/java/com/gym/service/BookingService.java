package com.gym.service;

import com.gym.dto.BookingDTO;
import com.gym.entity.Booking;

import java.util.List;

public interface BookingService {

  // 分页查询预约记录
  List<Booking> getBookingsByPage(Integer userId, String startTime, String endTime,
                                   Integer status, Integer pageNo, Integer pageSize);

  // 查询预约总数
  int countBookings(Integer userId, String startTime, String endTime, Integer status);

  // 根据ID查询预约
  Booking getBookingById(Integer id);

  // 新增或更新预约
  Booking addOrUpdateBooking(BookingDTO bookingDTO);

  // 取消预约
  Booking cancelBooking(Integer id, String cancelReason);

  // 删除预约
  int deleteBooking(Integer id);
}
