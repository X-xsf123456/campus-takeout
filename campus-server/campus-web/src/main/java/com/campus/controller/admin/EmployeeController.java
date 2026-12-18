package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.JwtClaimsConstant;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.dto.EmployeeDTO;
import com.campus.dto.EmployeeLoginDTO;
import com.campus.dto.EmployeePageQueryDTO;
import com.campus.dto.EmployeePasswordDTO;
import com.campus.entity.Employee;
import com.campus.properties.JwtProperties;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.EmployeeService;
import com.campus.utils.JwtUtil;
import com.campus.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
@Api(tags = "员工相关接口")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    @PostMapping("/login")
    @ApiOperation(value = "员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO.getUsername());

        Employee employee = employeeService.login(employeeLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        claims.put(JwtClaimsConstant.ROLE, employee.getRole());
        if (employee.getMerchantId() != null) {
            claims.put(JwtClaimsConstant.MERCHANT_ID, employee.getMerchantId());
        }
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .avatar(employee.getAvatar())
                .role(employee.getRole())
                .merchantId(employee.getMerchantId())
                .merchantName(employee.getMerchantName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    @PostMapping("/logout")
    @ApiOperation("员工退出")
    public Result<String> logout() {
        return Result.success();
    }

    @PostMapping
    @ApiOperation("新增员工")
    @RequireRole(RoleConstant.ADMIN)
    public Result save(@RequestBody EmployeeDTO employeeDTO) {
        employeeService.save(employeeDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @ApiOperation("员工分页查询")
    @RequireRole(RoleConstant.ADMIN)
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO) {
        PageResult pageResult = employeeService.pageQuery(employeePageQueryDTO);
        return Result.success(pageResult);
    }

    @PostMapping("/status/{status}")
    @ApiOperation("启用禁用员工账号")
    @RequireRole(RoleConstant.ADMIN)
    public Result startOrStop(@PathVariable Integer status, Long id) {
        employeeService.startOrStop(status, id);
        return Result.success();
    }

    @GetMapping("/profile")
    @ApiOperation("当前登录员工信息")
    public Result<Employee> profile() {
        Employee employee = employeeService.getById(com.campus.context.BaseContext.getCurrentId());
        return Result.success(employee);
    }

    @PutMapping("/avatar")
    @ApiOperation("修改当前登录账号头像")
    public Result updateAvatar(@RequestBody Map<String, String> body) {
        String avatar = body.get("avatar");
        if (avatar == null || avatar.trim().isEmpty()) {
            return Result.error("头像地址不能为空");
        }
        employeeService.updateAvatar(com.campus.context.BaseContext.getCurrentId(), avatar.trim());
        return Result.success();
    }

    @GetMapping("/{id}")
    @ApiOperation("根据id查询员工信息")
    @RequireRole(RoleConstant.ADMIN)
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }

    @PutMapping
    @ApiOperation("编辑员工信息")
    @RequireRole(RoleConstant.ADMIN)
    public Result update(@RequestBody EmployeeDTO employeeDTO) {
        employeeService.update(employeeDTO);
        return Result.success();
    }

    @PostMapping("/reset/{id}")
    @ApiOperation("重置密码")
    @RequireRole(RoleConstant.ADMIN)
    public Result resetPassword(@PathVariable Long id) {
        employeeService.resetPassword(id);
        return Result.success();
    }

    @PutMapping("/password")
    @ApiOperation("修改员工密码")
    @RequireRole(RoleConstant.ADMIN)
    public Result updatePassword(@RequestBody EmployeePasswordDTO passwordDTO) {
        employeeService.updatePassword(passwordDTO.getId(), passwordDTO.getPassword());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除员工")
    @RequireRole(RoleConstant.ADMIN)
    public Result delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id, BaseContext.getCurrentId());
        return Result.success();
    }

    @DeleteMapping("/batch")
    @ApiOperation("批量删除员工")
    @RequireRole(RoleConstant.ADMIN)
    public Result deleteBatch(@RequestBody List<Long> ids) {
        employeeService.deleteEmployees(ids, BaseContext.getCurrentId());
        return Result.success();
    }
}
