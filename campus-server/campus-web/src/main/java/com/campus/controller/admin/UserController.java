package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.dto.UserPageQueryDTO;
import com.campus.entity.User;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端用户管理
 */
@RestController("adminUserController")
@RequestMapping("/admin/user")
@Api(tags = "用户管理接口")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/page")
    @ApiOperation("用户分页查询")
    @RequireRole(RoleConstant.ADMIN)
    public Result<PageResult> page(UserPageQueryDTO queryDTO) {
        return Result.success(userService.pageQuery(queryDTO));
    }

    @GetMapping("/{id}")
    @ApiOperation("用户详情")
    @RequireRole(RoleConstant.ADMIN)
    public Result<User> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @PostMapping("/status/{status}")
    @ApiOperation("启用/禁用用户")
    @RequireRole(RoleConstant.ADMIN)
    public Result updateStatus(@PathVariable Integer status, Long id) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除用户")
    @RequireRole(RoleConstant.ADMIN)
    public Result delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @ApiOperation("批量删除用户")
    @RequireRole(RoleConstant.ADMIN)
    public Result deleteBatch(@RequestBody List<Long> ids) {
        userService.deleteUsers(ids);
        return Result.success();
    }
}
