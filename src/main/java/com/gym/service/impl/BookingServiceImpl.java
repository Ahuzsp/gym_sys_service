package com.gym.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.BookingDTO;
import com.gym.entity.Booking;
import com.gym.entity.Schedule;
import com.gym.mapper.BookingMapper;
import com.gym.mapper.ScheduleMapper;
import com.gym.service.BookingService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {

  @Autowired
  private BookingMapper bookingMapper;

  @Autowired
  private ScheduleMapper scheduleMapper;

  private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Override
  public List<Booking> getBookingsByPage(Integer userId, String startTime, String endTime,
                                          Integer status, Integer pageNo, Integer pageSize) {
    BookingMapper.QueryParams params = new BookingMapper.QueryParams();

    if (userId != null) {
      params.setUserId(userId);
    }
    if (startTime != null && !startTime.isEmpty()) {
      params.setStartTime(LocalDateTime.parse(startTime, DATE_TIME_FORMATTER));
    }
    if (endTime != null && !endTime.isEmpty()) {
      params.setEndTime(LocalDateTime.parse(endTime, DATE_TIME_FORMATTER));
    }
    if (status != null) {
      params.setStatus(status);
    }

    params.setOffset((pageNo - 1) * pageSize);
    params.setLimit(pageSize);

    return bookingMapper.selectBookingsByPage(params);
  }

  @Override
  public int countBookings(Integer userId, String startTime, String endTime, Integer status) {
    BookingMapper.QueryParams params = new BookingMapper.QueryParams();

    if (userId != null) {
      params.setUserId(userId);
    }
    if (startTime != null && !startTime.isEmpty()) {
      params.setStartTime(LocalDateTime.parse(startTime, DATE_TIME_FORMATTER));
    }
    if (endTime != null && !endTime.isEmpty()) {
      params.setEndTime(LocalDateTime.parse(endTime, DATE_TIME_FORMATTER));
    }
    if (status != null) {
      params.setStatus(status);
    }

    return bookingMapper.countBookingsByPage(params);
  }

  @Override
  public Booking getBookingById(Integer id) {
    return bookingMapper.selectById(id);
  }

  @Override
  public Booking addOrUpdateBooking(BookingDTO bookingDTO) {
    // 检查排期是否存在
    Schedule schedule = scheduleMapper.selectById(bookingDTO.getScheduleId());
    if (schedule == null) {
      throw new RuntimeException("排期不存在");
    }

    // 检查排期状态
    if (schedule.getStatus() == 0) {
      throw new RuntimeException("该排期已取消，无法预约");
    }

    // 检查是否已预约
    Booking existingBooking = bookingMapper.selectByUserIdAndScheduleId(
        bookingDTO.getUserId(), bookingDTO.getScheduleId());
    if (existingBooking != null && existingBooking.getStatus() == 1) {
      throw new RuntimeException("您已预约该排期，请勿重复预约");
    }

    // 如果有ID则是更新，否则是新增
    if (bookingDTO.getId() != null) {
      // 更新预约
      Booking booking = bookingMapper.selectById(bookingDTO.getId());
      if (booking == null) {
        throw new RuntimeException("预约记录不存在");
      }

      // 只能更新状态和取消原因
      if (bookingDTO.getStatus() != null) {
        booking.setStatus(bookingDTO.getStatus());
        if (bookingDTO.getStatus() == 0) {
          // 取消预约，记录取消时间
          booking.setCancelTime(LocalDateTime.now());
        }
      }
      if (bookingDTO.getCancelReason() != null) {
        booking.setCancelReason(bookingDTO.getCancelReason());
      }

      bookingMapper.update(booking);
      return bookingMapper.selectById(booking.getId());
    } else {
      // 新增预约
      Booking booking = new Booking();
      BeanUtils.copyProperties(bookingDTO, booking);
      booking.setStatus(1);  // 默认状态：已预约

      bookingMapper.insert(booking);

      // 更新排期的当前参与人数
      schedule.setCurrentParticipants(schedule.getCurrentParticipants() + 1);
      scheduleMapper.update(schedule);

      return bookingMapper.selectById(booking.getId());
    }
  }

  @Override
  public Booking cancelBooking(Integer id, String cancelReason) {
    Booking booking = bookingMapper.selectById(id);
    if (booking == null) {
      throw new RuntimeException("预约记录不存在");
    }

    if (booking.getStatus() == 0) {
      throw new RuntimeException("该预约已取消");
    }

    // 更新预约状态为已取消
    booking.setStatus(0);
    booking.setCancelReason(cancelReason);
    booking.setCancelTime(LocalDateTime.now());
    bookingMapper.update(booking);

    // 减少排期的当前参与人数
    Schedule schedule = scheduleMapper.selectById(booking.getScheduleId());
    if (schedule != null && schedule.getCurrentParticipants() > 0) {
      schedule.setCurrentParticipants(schedule.getCurrentParticipants() - 1);
      scheduleMapper.update(schedule);
    }

    return bookingMapper.selectById(booking.getId());
  }

  @Override
  public int deleteBooking(Integer id) {
    return bookingMapper.delete(id);
  }
}
