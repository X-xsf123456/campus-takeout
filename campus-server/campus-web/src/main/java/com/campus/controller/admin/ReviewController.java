package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.dto.ReviewPageQueryDTO;
import com.campus.dto.ReviewReplyDTO;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.ReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评价管理（管理员 / 商家）
 */
@RestController
@RequestMapping("/admin/review")
@Api(tags = "评价管理接口")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/page")
    @ApiOperation("评价分页查询")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result<PageResult> page(ReviewPageQueryDTO queryDTO) {
        if (RoleConstant.isMerchant(BaseContext.getRole())) {
            queryDTO.setMerchantId(BaseContext.getMerchantId());
        }
        return Result.success(reviewService.pageQuery(queryDTO));
    }

    @GetMapping("/stats")
    @ApiOperation("评价回复统计")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result<Map<String, Object>> stats() {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        return Result.success(reviewService.replyStats(merchantId));
    }

    @PutMapping("/reply")
    @ApiOperation("回复评价")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result reply(@RequestBody ReviewReplyDTO replyDTO) {
        reviewService.reply(replyDTO, BaseContext.getMerchantId(), BaseContext.getRole());
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @ApiOperation("显示/隐藏评价")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result updateStatus(@PathVariable Integer status, Long id) {
        reviewService.updateStatus(id, status,
                BaseContext.getMerchantId(), BaseContext.getRole());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除评价")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result delete(@PathVariable Long id) {
        reviewService.delete(id, BaseContext.getMerchantId(), BaseContext.getRole());
        return Result.success();
    }
}
