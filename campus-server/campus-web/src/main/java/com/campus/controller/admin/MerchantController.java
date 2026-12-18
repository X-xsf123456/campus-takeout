package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.dto.MerchantDTO;
import com.campus.dto.MerchantPageQueryDTO;
import com.campus.entity.Merchant;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.MerchantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家管理
 */
@RestController
@RequestMapping("/admin/merchant")
@Api(tags = "商家管理接口")
@Slf4j
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @GetMapping("/page")
    @ApiOperation("商家分页查询")
    @RequireRole(RoleConstant.ADMIN)
    public Result<PageResult> page(MerchantPageQueryDTO queryDTO) {
        return Result.success(merchantService.pageQuery(queryDTO));
    }

    @GetMapping("/list")
    @ApiOperation("商家列表")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result<List<Merchant>> list() {
        return Result.success(merchantService.listAll());
    }

    @GetMapping("/{id}")
    @ApiOperation("商家详情")
    public Result<Merchant> getById(@PathVariable Long id) {
        return Result.success(merchantService.getById(id));
    }

    @PostMapping
    @ApiOperation("新增商家")
    @RequireRole(RoleConstant.ADMIN)
    public Result save(@RequestBody MerchantDTO merchantDTO) {
        merchantService.save(merchantDTO);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改商家")
    @RequireRole(RoleConstant.ADMIN)
    public Result update(@RequestBody MerchantDTO merchantDTO) {
        merchantService.update(merchantDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @ApiOperation("商家营业状态")
    @RequireRole(RoleConstant.ADMIN)
    public Result updateStatus(@PathVariable Integer status, Long id) {
        merchantService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除商家")
    @RequireRole(RoleConstant.ADMIN)
    public Result delete(@PathVariable Long id) {
        merchantService.deleteMerchant(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @ApiOperation("批量删除商家")
    @RequireRole(RoleConstant.ADMIN)
    public Result deleteBatch(@RequestBody List<Long> ids) {
        merchantService.deleteMerchants(ids);
        return Result.success();
    }
}
