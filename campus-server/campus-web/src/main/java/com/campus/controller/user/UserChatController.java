package com.campus.controller.user;

import com.campus.constant.MessageConstant;
import com.campus.context.BaseContext;
import com.campus.dto.ChatSendDTO;
import com.campus.entity.ChatMessage;
import com.campus.result.Result;
import com.campus.service.ChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController("userChatController")
@RequestMapping("/user/chat")
@Api(tags = "用户端-订单沟通")
@Slf4j
public class UserChatController {

    @Autowired
    private ChatService chatService;

    @Value("${campus.upload.path:./uploads}")
    private String uploadPath;

    @PostMapping("/upload")
    @ApiOperation("上传聊天图片")
    public Result<String> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择图片");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只支持图片文件");
        }
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT)
                : ".png";
        if (!(".jpg".equals(extension) || ".jpeg".equals(extension) || ".png".equals(extension)
                || ".webp".equals(extension) || ".gif".equals(extension))) {
            return Result.error("仅支持 jpg、png、webp、gif 格式");
        }
        try {
            File dir = new File(uploadPath);
            if (!dir.exists() && !dir.mkdirs()) {
                return Result.error(MessageConstant.UPLOAD_FAILED);
            }
            String objectName = UUID.randomUUID().toString().replace("-", "") + extension;
            file.transferTo(new File(dir, objectName).getAbsoluteFile());
            return Result.success("/upload/" + objectName);
        } catch (IOException e) {
            log.error("聊天图片上传失败", e);
            return Result.error(MessageConstant.UPLOAD_FAILED);
        }
    }

    @GetMapping("/list")
    @ApiOperation("我的订单消息")
    public Result<List<ChatMessage>> list() {
        return Result.success(chatService.listForUser(BaseContext.getCurrentId()));
    }

    @GetMapping("/unread")
    @ApiOperation("未读消息数")
    public Result<Integer> unread() {
        return Result.success(chatService.unreadForUser(BaseContext.getCurrentId()));
    }

    @PostMapping("/send")
    @ApiOperation("发送订单消息")
    public Result send(@RequestBody ChatSendDTO sendDTO) {
        chatService.sendFromUser(BaseContext.getCurrentId(), sendDTO);
        return Result.success();
    }

    @PostMapping("/message/{id}/delete")
    @ApiOperation("删除自己的消息")
    public Result deleteMessage(@PathVariable Long id) {
        chatService.deleteUserMessage(BaseContext.getCurrentId(), id);
        return Result.success();
    }

    @PostMapping("/message/{id}/recall")
    @ApiOperation("撤回自己的消息")
    public Result recallMessage(@PathVariable Long id) {
        chatService.recallUserMessage(BaseContext.getCurrentId(), id);
        return Result.success();
    }

    @PostMapping("/conversation/{orderId}/delete")
    @ApiOperation("删除用户侧会话")
    public Result deleteConversation(@PathVariable Long orderId, @RequestParam String peerRole) {
        chatService.deleteUserConversation(BaseContext.getCurrentId(), orderId, peerRole);
        return Result.success();
    }

    @PostMapping("/read/{orderId}")
    @ApiOperation("标记订单会话已读")
    public Result markRead(@PathVariable Long orderId, @RequestParam String peerRole) {
        chatService.markUserRead(BaseContext.getCurrentId(), orderId, peerRole);
        return Result.success();
    }
}
