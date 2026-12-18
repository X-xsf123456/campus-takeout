package com.campus.controller.user;

import com.campus.constant.MessageConstant;
import com.campus.context.BaseContext;
import com.campus.dto.OrderReviewDTO;
import com.campus.dto.ReviewPageQueryDTO;
import com.campus.entity.Review;
import com.campus.result.PageResult;
import com.campus.result.Result;
import com.campus.service.ReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

/**
 * C端评价
 */
@RestController("userReviewController")
@RequestMapping("/user/review")
@Api(tags = "C端-评价接口")
@Slf4j
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Value("${campus.upload.path:./uploads}")
    private String uploadPath;

    @PostMapping("/upload")
    @ApiOperation("上传评价图片")
    public Result<String> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择评价图片");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("评价图片不能超过 5MB");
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
            log.error("评价图片上传失败", e);
            return Result.error(MessageConstant.UPLOAD_FAILED);
        }
    }

    @PostMapping("/submit")
    @ApiOperation("提交评价")
    public Result submit(@RequestBody OrderReviewDTO reviewDTO) {
        reviewService.add(BaseContext.getCurrentId(), reviewDTO);
        return Result.success();
    }

    @GetMapping("/order/{orderId}")
    @ApiOperation("查询订单评价")
    public Result<Review> getByOrder(@PathVariable Long orderId) {
        return Result.success(reviewService.getByOrderId(orderId));
    }

    @GetMapping("/merchant/{merchantId}")
    @ApiOperation("查看商家评价")
    public Result<PageResult> merchantReviews(@PathVariable Long merchantId,
                                              @RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "20") Integer pageSize) {
        ReviewPageQueryDTO queryDTO = new ReviewPageQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setPageSize(pageSize);
        queryDTO.setMerchantId(merchantId);
        queryDTO.setStatus(1);
        return Result.success(reviewService.pageQuery(queryDTO));
    }
}
