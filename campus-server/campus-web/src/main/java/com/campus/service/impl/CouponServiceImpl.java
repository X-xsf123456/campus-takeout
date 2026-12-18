package com.campus.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.constant.MessageConstant;
import com.campus.dto.CouponDTO;
import com.campus.dto.CouponPageQueryDTO;
import com.campus.entity.Coupon;
import com.campus.entity.Merchant;
import com.campus.entity.UserCoupon;
import com.campus.exception.BaseException;
import com.campus.mapper.CouponMapper;
import com.campus.mapper.MerchantMapper;
import com.campus.mapper.UserCouponMapper;
import com.campus.result.PageResult;
import com.campus.service.CouponService;
import com.campus.vo.CouponVO;
import com.campus.vo.MyCouponVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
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
public class CouponServiceImpl implements CouponService {

    private static final BigDecimal MAX_DISCOUNT = new BigDecimal("15.00");

    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public PageResult pageQuery(CouponPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<CouponVO> page = couponMapper.pageQuery(queryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void save(CouponDTO couponDTO) {
        validate(couponDTO);
        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(couponDTO, coupon);
        coupon.setReceived(0);
        if (coupon.getStatus() == null) {
            coupon.setStatus(1);
        }
        if (coupon.getTotal() == null) {
            coupon.setTotal(100);
        }
        if (coupon.getPerLimit() == null) {
            coupon.setPerLimit(1);
        }
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.insert(coupon);
    }

    @Override
    public void update(CouponDTO couponDTO) {
        validate(couponDTO);
        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(couponDTO, coupon);
        couponMapper.update(coupon);
    }

    private void validate(CouponDTO dto) {
        if (dto.getStartTime() != null && dto.getEndTime() != null
                && !dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new BaseException("结束时间必须晚于开始时间");
        }
        if (dto.getType() != null && dto.getType() == 2
                && (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ONE) >= 0
                || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0)) {
            throw new BaseException("折扣率应在 0 到 1 之间，例如 0.9 表示 9 折");
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        couponMapper.updateStatus(id, status);
    }

    @Override
    @Transactional
    public void deleteCoupons(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BaseException("请选择要删除的优惠券");
        }
        for (Long id : ids) {
            couponMapper.deleteUserCoupons(id);
            couponMapper.deleteById(id);
        }
    }

    @Override
    public List<CouponVO> listAvailable(Long userId) {
        List<CouponVO> list = couponMapper.listAvailable(userId);
        for (CouponVO vo : list) {
            int receivedCount = vo.getUserReceivedCount() == null ? 0 : vo.getUserReceivedCount();
            int perLimit = vo.getPerLimit() == null ? 1 : vo.getPerLimit();
            vo.setUserReceived(receivedCount >= perLimit);
            if (vo.getMerchantId() != null) {
                Merchant merchant = merchantMapper.getById(vo.getMerchantId());
                if (merchant != null) {
                    vo.setMerchantName(merchant.getName());
                }
            }
        }
        return list;
    }

    @Override
    @Transactional
    public void receive(Long couponId, Long userId) {
        Coupon coupon = couponMapper.getById(couponId);
        if (coupon == null) {
            throw new BaseException(MessageConstant.COUPON_NOT_FOUND);
        }
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStatus() == null || coupon.getStatus() != 1
                || now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BaseException(MessageConstant.COUPON_EXPIRED);
        }
        if (coupon.getReceived() != null && coupon.getTotal() != null
                && coupon.getReceived() >= coupon.getTotal()) {
            throw new BaseException(MessageConstant.COUPON_SOLD_OUT);
        }
        Integer received = couponMapper.countUserReceived(userId, couponId);
        if (received != null && received >= coupon.getPerLimit()) {
            throw new BaseException(MessageConstant.COUPON_RECEIVE_LIMIT);
        }

        int rows = couponMapper.incrementReceived(couponId);
        if (rows == 0) {
            throw new BaseException(MessageConstant.COUPON_SOLD_OUT);
        }

        UserCoupon userCoupon = UserCoupon.builder()
                .userId(userId)
                .couponId(couponId)
                .status(0)
                .receiveTime(now)
                .build();
        userCouponMapper.insert(userCoupon);
    }

    @Override
    public List<MyCouponVO> myCoupons(Long userId, Integer status) {
        userCouponMapper.expireCoupons();
        return userCouponMapper.listByUser(userId, status);
    }

    @Override
    public List<MyCouponVO> availableForOrder(Long userId, Long merchantId, BigDecimal amount) {
        List<MyCouponVO> list = userCouponMapper.listAvailableForOrder(userId, merchantId, amount);
        for (MyCouponVO vo : list) {
            BigDecimal discount = calc(vo, amount);
            vo.setDiscount(discount);
            vo.setAvailable(discount.compareTo(BigDecimal.ZERO) > 0);
        }
        list.sort((a, b) -> b.getDiscount().compareTo(a.getDiscount()));
        return list;
    }

    @Override
    public BigDecimal calculateDiscount(Long userCouponId, Long userId, Long merchantId, BigDecimal amount) {
        UserCoupon userCoupon = userCouponMapper.getById(userCouponId);
        if (userCoupon == null || !userCoupon.getUserId().equals(userId)) {
            throw new BaseException(MessageConstant.COUPON_NOT_FOUND);
        }
        if (userCoupon.getStatus() != null && userCoupon.getStatus() != 0) {
            throw new BaseException(MessageConstant.COUPON_USED);
        }
        Coupon coupon = couponMapper.getById(userCoupon.getCouponId());
        if (coupon == null) {
            throw new BaseException(MessageConstant.COUPON_NOT_FOUND);
        }
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStatus() != 1 || now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BaseException(MessageConstant.COUPON_EXPIRED);
        }
        if (coupon.getMerchantId() != null && !coupon.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.COUPON_MERCHANT_NOT_MATCH);
        }
        if (amount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BaseException(MessageConstant.COUPON_NOT_MATCH);
        }
        MyCouponVO vo = new MyCouponVO();
        BeanUtils.copyProperties(coupon, vo);
        return calc(vo, amount);
    }

    private BigDecimal calc(MyCouponVO coupon, BigDecimal amount) {
        if (coupon.getMinAmount() != null && amount.compareTo(coupon.getMinAmount()) < 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal discount;
        if (coupon.getType() != null && coupon.getType() == 1) {
            discount = coupon.getAmount();
        } else {
            discount = amount.multiply(BigDecimal.ONE.subtract(coupon.getAmount()))
                    .min(MAX_DISCOUNT);
        }
        if (discount == null || discount.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return discount.min(amount).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void markUsed(Long userCouponId, Long userId, Long orderId) {
        int rows = userCouponMapper.useCoupon(userCouponId, userId, orderId, LocalDateTime.now());
        if (rows == 0) {
            throw new BaseException(MessageConstant.COUPON_USED);
        }
    }

    @Override
    public Map<String, Object> stats(Long couponId) {
        return userCouponMapper.statsByCoupon(couponId);
    }
}
