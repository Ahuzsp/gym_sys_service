package com.gym.mapper;

import com.gym.entity.Booking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BookingMapper {

  // 分页查询预约记录（支持按会员ID、时间范围、状态筛选）
  List<Booking> selectBookingsByPage(
      @Param("params") QueryParams params
  );

  // 查询预约总数（用于分页）
  int countBookingsByPage(
      @Param("params") QueryParams params
  );

  // 根据ID查询预约
  Booking selectById(Integer id);

  // 查询会员是否已预约某个排期
  Booking selectByUserIdAndScheduleId(@Param("userId") Integer userId, @Param("scheduleId") Integer scheduleId);

  // 新增预约
  int insert(Booking booking);

  // 更新预约（取消、完成等）
  int update(Booking booking);

  // 删除预约
  int delete(Integer id);

  // 查询参数封装类
  class QueryParams {
    private Integer userId;
    private LocalDateTime startTime;  // 预约开始时间
    private LocalDateTime endTime;    // 预约结束时间
    private Integer status;
    private Integer offset;
    private Integer limit;

    public Integer getUserId() {
      return userId;
    }

    public void setUserId(Integer userId) {
      this.userId = userId;
    }

    public LocalDateTime getStartTime() {
      return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
      this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
      return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
      this.endTime = endTime;
    }

    public Integer getStatus() {
      return status;
    }

    public void setStatus(Integer status) {
      this.status = status;
    }

    public Integer getOffset() {
      return offset;
    }

    public void setOffset(Integer offset) {
      this.offset = offset;
    }

    public Integer getLimit() {
      return limit;
    }

    public void setLimit(Integer limit) {
      this.limit = limit;
    }
  }
}
