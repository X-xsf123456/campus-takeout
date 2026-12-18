package com.campus.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ReviewPageQueryDTO implements Serializable {

    private int page;

    private int pageSize;

    private Long merchantId;

    private Integer rating;

    private Integer status;

    /** 回复状态：null 全部，0 未回复，1 已回复 */
    private Integer replyStatus;

    private String keyword;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
