package com.campus.controller.user;

import com.campus.context.BaseContext;
import com.campus.result.Result;
import com.campus.service.CouponService;
import com.campus.vo.CouponVO;
import com.campus.vo.MyCouponVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * C端优惠券
 */
@RestController("userCouponController")
@RequestMapping("/user/coupon")
@Api(tags = "C端-优惠券接口")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping("/list")
    @ApiOperation("可领取的优惠券")
    public Result<List<CouponVO>> list() {
        return Result.success(couponService.listAvailable(BaseContext.getCurrentId()));
    }

    @GetMapping("/claimableCount")
    @ApiOperation("可领取优惠券数量（用户端红点）")
    public Result<Integer> claimableCount() {
        List<CouponVO> list = couponService.listAvailable(BaseContext.getCurrentId());
        int count = (int) list.stream()
                .filter(vo -> !Boolean.TRUE.equals(vo.getUserReceived()))
                .count();
        return Result.success(count);
    }

    @PostMapping("/receive/{id}")
    @ApiOperation("领取优惠券")
    public Result receive(@PathVariable("id") Long couponId) {
        couponService.receive(couponId, BaseContext.getCurrentId());
        return Result.success();
    }

    @GetMapping("/my")
    @ApiOperation("我的优惠券")
    public Result<List<MyCouponVO>> my(Integer status) {
        return Result.success(couponService.myCoupons(BaseContext.getCurrentId(), status));
    }

    @GetMapping("/available")
    @ApiOperation("当前订单可用优惠券")
    public Result<List<MyCouponVO>> available(Long merchantId, BigDecimal amount) {
        return Result.success(couponService.availableForOrder(
                BaseContext.getCurrentId(), merchantId, amount == null ? BigDecimal.ZERO : amount));
    }
}
