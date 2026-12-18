package com.campus.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户催单提醒
 */
@Data
public class ReminderVO implements Serializable {

    private Long id;

    private Long orderId;

    private String orderNumber;

    private String content;

    private LocalDateTime createTime;
}
