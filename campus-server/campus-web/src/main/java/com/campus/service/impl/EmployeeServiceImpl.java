package com.campus.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.constant.MessageConstant;
import com.campus.constant.PasswordConstant;
import com.campus.constant.RoleConstant;
import com.campus.constant.StatusConstant;
import com.campus.context.BaseContext;
import com.campus.dto.EmployeeDTO;
import com.campus.dto.EmployeeLoginDTO;
import com.campus.dto.EmployeePageQueryDTO;
import com.campus.entity.Employee;
import com.campus.entity.Merchant;
import com.campus.exception.AccountLockedException;
import com.campus.exception.AccountNotFoundException;
import com.campus.exception.BaseException;
import com.campus.exception.PasswordErrorException;
import com.campus.mapper.EmployeeMapper;
import com.campus.mapper.MerchantMapper;
import com.campus.result.PageResult;
import com.campus.service.EmployeeService;
import com.campus.service.PasswordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private PasswordService passwordService;

    @Override
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        Employee employee = employeeMapper.getByUsername(employeeLoginDTO.getUsername());

        if (employee == null || Integer.valueOf(1).equals(employee.getDeleted())) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        if (!passwordService.matches(employeeLoginDTO.getPassword(), employee.getPassword())) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        // 历史 MD5 密码登录成功后自动升级为 BCrypt
        if (passwordService.isLegacyMd5(employee.getPassword())) {
            String encoded = passwordService.encode(employeeLoginDTO.getPassword());
            employeeMapper.update(Employee.builder().id(employee.getId()).password(encoded).build());
            employee.setPassword(encoded);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        if (RoleConstant.isMerchant(employee.getRole())
                && (employee.getMerchantId() == null
                || merchantMapper.getById(employee.getMerchantId()) == null)) {
            throw new AccountLockedException("所属商家不存在或已删除");
        }

        if (employee.getMerchantId() != null) {
            Merchant merchant = merchantMapper.getById(employee.getMerchantId());
            if (merchant != null) {
                employee.setMerchantName(merchant.getName());
            }
        }
        return employee;
    }

    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee exist = employeeMapper.getByUsername(employeeDTO.getUsername());
        if (exist != null) {
            throw new BaseException(MessageConstant.ALREADY_EXISTS);
        }

        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);

        if (employee.getRole() == null) {
            employee.setRole(RoleConstant.ADMIN);
        }
        if (RoleConstant.isMerchant(employee.getRole()) && employee.getMerchantId() == null) {
            throw new BaseException("商家账号必须选择所属商家");
        }
        if (!RoleConstant.isMerchant(employee.getRole())) {
            employee.setMerchantId(null);
        }

        employee.setStatus(StatusConstant.ENABLE);
        employee.setPassword(passwordService.encode(PasswordConstant.DEFAULT_PASSWORD));

        employeeMapper.insert(employee);
    }

    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        Employee employee = Employee.builder()
                .status(status)
                .id(id)
                .build();
        employeeMapper.update(employee);
    }

    @Override
    public Employee getById(Long id) {
        Employee employee = employeeMapper.getById(id);
        if (employee != null) {
            employee.setPassword("****");
        }
        return employee;
    }

    @Override
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);

        String username = employeeDTO.getUsername() == null
                ? "" : employeeDTO.getUsername().trim();
        if (username.isEmpty()) {
            throw new BaseException("请输入账号");
        }
        if (!username.matches("^[A-Za-z0-9_]{3,20}$")) {
            throw new BaseException("账号需为 3-20 位字母、数字或下划线");
        }
        Employee sameName = employeeMapper.getByUsername(username);
        if (sameName != null && !sameName.getId().equals(employeeDTO.getId())) {
            throw new BaseException("该账号已被使用");
        }
        employee.setUsername(username);

        employee.setPassword(null);
        employee.setUpdateTime(LocalDateTime.now());
        employee.setUpdateUser(BaseContext.getCurrentId());

        if (employee.getRole() != null && !RoleConstant.isMerchant(employee.getRole())) {
            employee.setMerchantId(null);
        }
        employeeMapper.update(employee);
    }

    @Override
    public void updateAvatar(Long id, String avatar) {
        Employee employee = Employee.builder()
                .id(id)
                .avatar(avatar)
                .updateTime(LocalDateTime.now())
                .updateUser(id)
                .build();
        employeeMapper.update(employee);
    }

    @Override
    public void resetPassword(Long id) {
        Employee employee = Employee.builder()
                .id(id)
                .password(passwordService.encode(PasswordConstant.DEFAULT_PASSWORD))
                .build();
        employeeMapper.update(employee);
    }

    @Override
    public void updatePassword(Long id, String password) {
        if (id == null) {
            throw new BaseException("员工不存在");
        }
        if (password == null || password.length() < 6 || password.length() > 20) {
            throw new BaseException("密码长度需为 6-20 位");
        }
        Employee employee = employeeMapper.getById(id);
        if (employee == null) {
            throw new BaseException("员工不存在");
        }
        Employee update = Employee.builder()
                .id(id)
                .password(passwordService.encode(password))
                .build();
        employeeMapper.update(update);
    }

    @Override
    public void deleteEmployee(Long id, Long currentId) {
        if (id == null) {
            throw new BaseException("员工不存在");
        }
        if (id.equals(currentId)) {
            throw new BaseException("不能删除当前登录账号");
        }
        Employee employee = employeeMapper.getById(id);
        if (employee == null || Integer.valueOf(1).equals(employee.getDeleted())) {
            throw new BaseException("员工不存在");
        }
        // 物理删除，释放账号和手机号，避免再次添加时提示已被使用
        employeeMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteEmployees(List<Long> ids, Long currentId) {
        if (ids == null || ids.isEmpty()) {
            throw new BaseException("请选择要删除的员工");
        }
        for (Long id : ids) {
            deleteEmployee(id, currentId);
        }
    }
}
