package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 发送订单沟通消息
 */
@Data
public class ChatSendDTO implements Serializable {

    private Long orderId;

    /** 用户端发送时使用：MERCHANT 或 RIDER */
    private String receiverRole;

    private String content;

    /** TEXT / IMAGE */
    private String messageType;

    private String image;
}
