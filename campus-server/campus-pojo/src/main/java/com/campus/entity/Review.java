package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户评价
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long orderId;

    private Long userId;

    private Long merchantId;

    // 1-5 星
    private Integer rating;

    private String content;

    // 图片，逗号分隔
    private String images;

    private String reply;

    // 商家回复图片，逗号分隔
    private String replyImages;

    private LocalDateTime replyTime;

    // 1显示 0隐藏
    private Integer status;

    private LocalDateTime createTime;

    // ===== 非数据库字段，前端展示用 =====
    private String userName;

    private String userAvatar;

    private String orderNumber;
}
