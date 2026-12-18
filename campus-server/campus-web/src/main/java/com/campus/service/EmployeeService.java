package com.campus.service;

import com.campus.dto.EmployeeDTO;
import com.campus.dto.EmployeeLoginDTO;
import com.campus.dto.EmployeePageQueryDTO;
import com.campus.entity.Employee;
import com.campus.result.PageResult;

import java.util.List;

public interface EmployeeService {

    Employee login(EmployeeLoginDTO employeeLoginDTO);

    void save(EmployeeDTO employeeDTO);

    PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    void startOrStop(Integer status, Long id);

    Employee getById(Long id);

    void update(EmployeeDTO employeeDTO);

    /**
     * 修改当前登录账号头像
     */
    void updateAvatar(Long id, String avatar);

    /**
     * 重置密码为默认密码
     */
    void resetPassword(Long id);

    void updatePassword(Long id, String password);

    void deleteEmployee(Long id, Long currentId);

    void deleteEmployees(List<Long> ids, Long currentId);
}
