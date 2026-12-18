package com.campus.controller.admin;

import com.campus.annotation.RequireRole;
import com.campus.constant.MessageConstant;
import com.campus.constant.RoleConstant;
import com.campus.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

/**
 * 通用接口：本地文件上传（替代阿里云 OSS）
 */
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
@RequireRole({RoleConstant.ADMIN, RoleConstant.MERCHANT, RoleConstant.RIDER})
public class CommonController {

    @Value("${campus.upload.path:./uploads}")
    private String uploadPath;

    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error(MessageConstant.UPLOAD_FAILED);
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
                ? originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT) : ".png";
        if (!(".jpg".equals(extension) || ".jpeg".equals(extension) || ".png".equals(extension)
                || ".webp".equals(extension) || ".gif".equals(extension))) {
            return Result.error("仅支持 jpg、png、webp、gif 格式");
        }
        try {
            String objectName = UUID.randomUUID().toString().replace("-", "") + extension;

            File dir = new File(uploadPath);
            if (!dir.exists() && !dir.mkdirs()) {
                return Result.error(MessageConstant.UPLOAD_FAILED);
            }
            file.transferTo(new File(dir, objectName).getAbsoluteFile());
            return Result.success("/upload/" + objectName);
        } catch (IOException e) {
            log.error("文件上传失败", e);
        }
        return Result.error(MessageConstant.UPLOAD_FAILED);
    }
}
