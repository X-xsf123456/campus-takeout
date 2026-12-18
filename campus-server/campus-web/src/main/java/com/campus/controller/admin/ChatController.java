package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.dto.ChatSendDTO;
import com.campus.entity.ChatMessage;
import com.campus.result.Result;
import com.campus.service.ChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/chat")
@Api(tags = "管理端-订单沟通")
@RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT, RoleConstant.RIDER})
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/list")
    @ApiOperation("订单沟通消息")
    public Result<List<ChatMessage>> list() {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        return Result.success(chatService.listForEmployee(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId));
    }

    @GetMapping("/unread")
    @ApiOperation("未读消息数")
    public Result<Integer> unread() {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        return Result.success(chatService.unreadForEmployee(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId));
    }

    @PostMapping("/send")
    @ApiOperation("发送订单消息")
    public Result send(@RequestBody ChatSendDTO sendDTO) {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        chatService.sendFromEmployee(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId, sendDTO);
        return Result.success();
    }

    @PostMapping("/message/{id}/delete")
    @ApiOperation("删除消息")
    public Result deleteMessage(@PathVariable Long id) {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        chatService.deleteMessage(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId, id);
        return Result.success();
    }

    @PostMapping("/message/{id}/recall")
    @ApiOperation("撤回消息")
    public Result recallMessage(@PathVariable Long id) {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        chatService.recallMessage(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId, id);
        return Result.success();
    }

    @PostMapping("/conversation/{orderId}/delete")
    @ApiOperation("删除当前账号的会话")
    public Result deleteConversation(@PathVariable Long orderId) {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        chatService.deleteConversation(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId, orderId);
        return Result.success();
    }

    @PostMapping("/read/{orderId}")
    @ApiOperation("标记订单会话已读")
    public Result markRead(@PathVariable Long orderId) {
        Long merchantId = RoleConstant.isMerchant(BaseContext.getRole())
                ? BaseContext.getMerchantId() : null;
        chatService.markEmployeeRead(
                BaseContext.getCurrentId(), BaseContext.getRole(), merchantId, orderId);
        return Result.success();
    }
}
