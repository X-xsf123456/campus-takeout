package com.campus.service;

import com.campus.dto.OrderReviewDTO;
import com.campus.dto.ReviewPageQueryDTO;
import com.campus.dto.ReviewReplyDTO;
import com.campus.entity.Review;
import com.campus.result.PageResult;

import java.util.Map;

public interface ReviewService {

    PageResult pageQuery(ReviewPageQueryDTO queryDTO);

    Map<String, Object> replyStats(Long merchantId);

    /**
     * 用户对已完成订单发表评价
     */
    void add(Long userId, OrderReviewDTO reviewDTO);

    /**
     * 商家/管理员回复评价
     */
    void reply(ReviewReplyDTO replyDTO, Long merchantId, Integer role);

    /**
     * 显示/隐藏评价
     */
    void updateStatus(Long id, Integer status, Long merchantId, Integer role);

    void delete(Long id, Long merchantId, Integer role);

    Review getByOrderId(Long orderId);
}
