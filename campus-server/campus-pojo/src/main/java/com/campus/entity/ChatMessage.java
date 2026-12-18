package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单沟通消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long orderId;

    /** USER / MERCHANT / RIDER / ADMIN */
    private String senderRole;

    private Long senderId;

    /** USER / MERCHANT / RIDER */
    private String receiverRole;

    private Long receiverId;

    private String content;

    /** TEXT / IMAGE */
    private String messageType;

    private String image;

    /** 0 未读 1 已读 */
    private Integer isRead;

    /** 管理员是否已读 */
    private Integer isAdminRead;

    /** 0 正常 1 已删除 */
    private Integer isDeleted;

    /** 0 正常 1 已撤回 */
    private Integer isRecalled;

    private Integer deletedMerchant;

    private Integer deletedRider;

    private Integer deletedUserMerchant;

    private Integer deletedUserRider;

    private LocalDateTime createTime;

    // 非数据库字段，列表展示用
    private String orderNumber;

    private String userName;

    private String userAvatar;

    private String merchantName;

    private String merchantLogo;

    private String riderName;

    private String riderAvatar;

    private String adminAvatar;

    private Long merchantId;

    private Long riderId;
}
