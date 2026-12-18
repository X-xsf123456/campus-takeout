package com.campus.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.constant.MessageConstant;
import com.campus.constant.RoleConstant;
import com.campus.dto.OrderReviewDTO;
import com.campus.dto.ReviewPageQueryDTO;
import com.campus.dto.ReviewReplyDTO;
import com.campus.entity.Orders;
import com.campus.entity.Review;
import com.campus.exception.BaseException;
import com.campus.mapper.MerchantMapper;
import com.campus.mapper.OrderMapper;
import com.campus.mapper.ReviewMapper;
import com.campus.result.PageResult;
import com.campus.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public PageResult pageQuery(ReviewPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<Review> page = reviewMapper.pageQuery(queryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public Map<String, Object> replyStats(Long merchantId) {
        return reviewMapper.replyStats(merchantId);
    }

    @Override
    @Transactional
    public void add(Long userId, OrderReviewDTO reviewDTO) {
        Orders orders = orderMapper.getById(reviewDTO.getOrderId());
        if (orders == null || !orders.getUserId().equals(userId)) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Orders.COMPLETED.equals(orders.getStatus())) {
            throw new BaseException(MessageConstant.REVIEW_NOT_ALLOWED);
        }
        if (reviewMapper.getByOrderId(orders.getId()) != null) {
            throw new BaseException(MessageConstant.REVIEW_EXISTS);
        }
        Integer rating = reviewDTO.getRating();
        if (rating == null || rating < 1 || rating > 5) {
            throw new BaseException("评分应在 1-5 之间");
        }

        String images = "";
        List<String> imageList = reviewDTO.getImages();
        if (imageList != null && !imageList.isEmpty()) {
            if (imageList.size() > 6) {
                throw new BaseException("最多上传 6 张评价图片");
            }
            images = String.join(",", imageList);
        }

        Review review = Review.builder()
                .orderId(orders.getId())
                .userId(userId)
                .merchantId(orders.getMerchantId())
                .rating(rating)
                .content(reviewDTO.getContent())
                .images(images)
                .status(1)
                .createTime(LocalDateTime.now())
                .build();
        reviewMapper.insert(review);

        BigDecimal avg = reviewMapper.avgRating(orders.getMerchantId());
        if (avg != null) {
            merchantMapper.updateRating(orders.getMerchantId(), avg.setScale(1, RoundingMode.HALF_UP));
        }
    }

    @Override
    public void reply(ReviewReplyDTO replyDTO, Long merchantId, Integer role) {
        Review review = reviewMapper.getById(replyDTO.getId());
        if (review == null) {
            throw new BaseException("评价不存在");
        }
        if (RoleConstant.isMerchant(role) && !review.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.NO_PERMISSION);
        }
        String replyImages = "";
        if (replyDTO.getImages() != null && !replyDTO.getImages().isEmpty()) {
            if (replyDTO.getImages().size() > 6) {
                throw new BaseException("最多上传 6 张回复图片");
            }
            replyImages = String.join(",", replyDTO.getImages());
        }
        reviewMapper.reply(review.getId(), replyDTO.getReply(), replyImages, LocalDateTime.now());
    }

    @Override
    public void updateStatus(Long id, Integer status, Long merchantId, Integer role) {
        Review review = reviewMapper.getById(id);
        if (review == null) {
            throw new BaseException("评价不存在");
        }
        if (RoleConstant.isMerchant(role) && !review.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.NO_PERMISSION);
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new BaseException("评价状态不合法");
        }
        reviewMapper.updateStatus(id, status);
    }

    @Override
    public void delete(Long id, Long merchantId, Integer role) {
        Review review = reviewMapper.getById(id);
        if (review == null) {
            throw new BaseException("评价不存在");
        }
        if (RoleConstant.isMerchant(role) && !review.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.NO_PERMISSION);
        }
        reviewMapper.deleteById(id);
    }

    @Override
    public Review getByOrderId(Long orderId) {
        return reviewMapper.getByOrderId(orderId);
    }
}
