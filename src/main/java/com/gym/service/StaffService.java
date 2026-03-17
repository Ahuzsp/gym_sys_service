package com.gym.service;

import com.gym.dto.RegisterDto;
import com.gym.entity.StaffUser;
import com.gym.entity.StaffRole;
import java.util.List;
import java.util.Map;

public interface StaffService {
  StaffUser register(RegisterDto staffUser);

  StaffUser findByName(String username);

  void updateLoginTime(Integer id);

  List<StaffRole> selectAll();

  List<StaffUser> selectAllStaffs();

  /**
   * 根据条件查询员工列表（带分页）
   * @param params 查询参数：keywords, roleType, status, tags, pageNo, pageSize
   * @return 查询结果和分页信息
   */
  Map<String, Object> selectStaffsWithConditions(Map<String, Object> params);

  Boolean addOrUpdateStaff(StaffUser staffUser);

  Boolean deleteStaff(Integer id);
}
