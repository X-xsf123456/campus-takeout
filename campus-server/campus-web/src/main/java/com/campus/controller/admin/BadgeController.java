package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.mapper.BadgeMapper;
import com.campus.result.Result;
import com.campus.service.ChatService;
import com.campus.vo.BadgeVO;
import com.campus.vo.ReminderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

/**
 * 管理端菜单红点数量
 */
@RestController
@RequestMapping("/admin/badges")
@Api(tags = "管理端红点数量")
public class BadgeController {

    @Autowired
    private BadgeMapper badgeMapper;

    @Autowired
    private ChatService chatService;

    @GetMapping
    @ApiOperation("获取当前账号的菜单红点数量")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT, RoleConstant.RIDER})
    public Result<BadgeVO> badges() {
        Integer role = BaseContext.getRole();
        Long merchantId = RoleConstant.isMerchant(role) ? BaseContext.getMerchantId() : null;
        BadgeVO vo = new BadgeVO();
        if (RoleConstant.isRider(role)) {
            vo.setRiderPool(badgeMapper.riderPool());
            vo.setRiderMine(badgeMapper.riderMine(BaseContext.getCurrentId()));
            vo.setChatUnread(chatService.unreadForEmployee(BaseContext.getCurrentId(), role, null));
            return Result.success(vo);
        }
        vo.setPendingOrders(badgeMapper.pendingOrders(merchantId));
        vo.setWarningStock(badgeMapper.warningStock(merchantId));
        vo.setPendingReviews(badgeMapper.pendingReviews(merchantId));
        vo.setChatUnread(chatService.unreadForEmployee(
                BaseContext.getCurrentId(), role, merchantId));
        return Result.success(vo);
    }

    @GetMapping("/reminders")
    @ApiOperation("最近的用户催单提醒")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result<List<ReminderVO>> reminders() {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        List<ReminderVO> list = badgeMapper.recentReminders(merchantId);
        return Result.success(list == null ? Collections.emptyList() : list);
    }

    @PostMapping("/reminders/{id}/ack")
    @ApiOperation("标记催单已知晓")
    @RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT})
    public Result acknowledgeReminder(@PathVariable("id") Long id) {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        badgeMapper.acknowledgeReminder(id, merchantId);
        return Result.success();
    }
}
