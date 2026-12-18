package com.campus.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class OrderReviewDTO implements Serializable {

    private Long orderId;

    // 1-5
    private Integer rating;

    private String content;

    private List<String> images;
}
