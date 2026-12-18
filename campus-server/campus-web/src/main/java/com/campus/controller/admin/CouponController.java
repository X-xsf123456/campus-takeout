package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.dto.CouponDTO;
import com.campus.dto.CouponPageQueryDTO;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.CouponService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 优惠券管理
 */
@RestController
@RequestMapping("/admin/coupon")
@Api(tags = "优惠券管理接口")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping("/page")
    @ApiOperation("优惠券分页查询")
    @RequireRole(RoleConstant.ADMIN)
    public Result<PageResult> page(CouponPageQueryDTO queryDTO) {
        return Result.success(couponService.pageQuery(queryDTO));
    }

    @PostMapping
    @ApiOperation("新增优惠券")
    @RequireRole(RoleConstant.ADMIN)
    public Result save(@RequestBody CouponDTO couponDTO) {
        couponService.save(couponDTO);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改优惠券")
    @RequireRole(RoleConstant.ADMIN)
    public Result update(@RequestBody CouponDTO couponDTO) {
        couponService.update(couponDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @ApiOperation("启用/停用优惠券")
    @RequireRole(RoleConstant.ADMIN)
    public Result updateStatus(@PathVariable Integer status, Long id) {
        couponService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/batch")
    @ApiOperation("批量删除优惠券")
    @RequireRole(RoleConstant.ADMIN)
    public Result deleteBatch(@RequestBody List<Long> ids) {
        couponService.deleteCoupons(ids);
        return Result.success();
    }

    @GetMapping("/stats/{id}")
    @ApiOperation("优惠券领取使用统计")
    @RequireRole(RoleConstant.ADMIN)
    public Result<Map<String, Object>> stats(@PathVariable Long id) {
        return Result.success(couponService.stats(id));
    }
}
