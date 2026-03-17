package com.gym.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.RegisterDto;
import com.gym.entity.StaffUser;
import com.gym.entity.StaffRole;
import com.gym.mapper.StaffMapper;
import com.gym.service.StaffService;
import com.gym.utils.CryptoUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.LocalDateTime;

@Service
public class StaffServiceImpl implements StaffService {

  @Autowired
  StaffMapper staffMapper;

  private static final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public StaffUser register(RegisterDto registerDTO) {
    StaffUser staffUser = new StaffUser();
    BeanUtils.copyProperties(registerDTO, staffUser);
    checkStaffUser(staffUser);
    staffMapper.register(staffUser);
    return staffUser;
  }

  private StaffUser checkStaffUser(StaffUser staffUser) {
    if (staffUser.getStatus() == null) {
      staffUser.setStatus(1);
    }
    staffUser.setCreatedAt(LocalDateTime.now());
    staffUser.setUpdatedAt(LocalDateTime.now());
    // 查询是否有同名用户
    StaffUser user = staffMapper.findByName(staffUser.getUsername());
    if (user != null) {
      throw new RuntimeException("用户名重复！");
    }
    // 密码加密
    String hashPassword = CryptoUtil.hashPassword(staffUser.getPassword());
    staffUser.setPassword(hashPassword);
    // 处理 tags 字段：List<String> 转 JSON 字符串
    if (staffUser.getTags() != null && !staffUser.getTags().isEmpty()) {
      try {
        String tagsStr = objectMapper.writeValueAsString(staffUser.getTags());
        staffUser.setTagsStr(tagsStr);
      } catch (Exception e) {
        staffUser.setTagsStr("[]");
      }
    } else {
      staffUser.setTagsStr("[]");
    }
    return staffUser;
  }

  @Override
  public StaffUser findByName(String username) {
    StaffUser staffUser = staffMapper.findByName(username);
    if (staffUser != null) {
      convertTags(staffUser);
    }
    return staffUser;
  }

  @Override
  public void updateLoginTime(Integer id) {
    staffMapper.updateLoginTime(id);
  }

  @Override
  public List<StaffRole> selectAll() {
    return staffMapper.selectAll();
  }

  @Override
  public List<StaffUser> selectAllStaffs() {
    List<StaffUser> staffs = staffMapper.selectAllStaffs();
    convertTagsList(staffs);
    return staffs;
  }

  @Override
  public Map<String, Object> selectStaffsWithConditions(Map<String, Object> params) {
    // 获取分页参数
    Integer pageNo = params.get("pageNo") != null ? (Integer) params.get("pageNo") : 1;
    Integer pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : 10;

    // 计算偏移量
    Integer offset = (pageNo - 1) * pageSize;

    // 设置偏移量和页大小到参数中
    params.put("offset", offset);
    params.put("pageSize", pageSize);

    // 查询数据
    List<StaffUser> staffs = staffMapper.selectStaffsWithConditions(params);
    // 转换 tags 字段
    convertTagsList(staffs);

    // 查询总数
    Map<String, Object> countParams = new HashMap<>(params);
    countParams.remove("pageNo");
    countParams.remove("pageSize");
    countParams.remove("offset");
    Integer total = staffMapper.countStaffsWithConditions(countParams);

    // 计算总页数
    // Integer totalPages = (total + pageSize - 1) / pageSize;

    // 返回结果
    Map<String, Object> result = new HashMap<>();
    result.put("list", staffs);
    result.put("total", total);
    // result.put("pageNo", pageNo);
    // result.put("pageSize", pageSize);
    // result.put("totalPages", totalPages);

    return result;
  }

  /**
   * 将 tagsStr 转换为 tags List<String>
   */
  private void convertTags(StaffUser staffUser) {
    String tagsStr = staffUser.getTagsStr();
    if (tagsStr != null && !tagsStr.isEmpty()) {
      try {
        List<String> tags = objectMapper.readValue(tagsStr, new TypeReference<List<String>>() {});
        staffUser.setTags(tags);
      } catch (Exception e) {
        staffUser.setTags(new ArrayList<>());
      }
    } else {
      staffUser.setTags(new ArrayList<>());
    }
  }

  /**
   * 批量转换 tags 字段
   */
  private void convertTagsList(List<StaffUser> staffList) {
    if (staffList != null) {
      staffList.forEach(this::convertTags);
    }
  }

  @Override
  public Boolean addOrUpdateStaff(StaffUser staffUser) {
    // 如果staffUser.getTags()不为空，则转换为JSON字符串
    if (staffUser.getTags() != null && !staffUser.getTags().isEmpty()) {
      try {
        String tagsStr = objectMapper.writeValueAsString(staffUser.getTags());
        staffUser.setTagsStr(tagsStr);
      } catch (Exception e) {
        staffUser.setTagsStr("[]");
      }
    }
    if (staffUser.getId() != null) {
      return staffMapper.updateStaff(staffUser);
    }
    checkStaffUser(staffUser);
    return staffMapper.addStaff(staffUser);
  }

  @Override
  public Boolean deleteStaff(Integer id) {
    return staffMapper.deleteStaff(id);
  }
}
