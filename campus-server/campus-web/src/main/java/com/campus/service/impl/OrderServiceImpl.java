package com.campus.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.constant.MessageConstant;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.dto.*;
import com.campus.entity.*;
import com.campus.exception.AddressBookBusinessException;
import com.campus.exception.OrderBusinessException;
import com.campus.exception.ShoppingCartBusinessException;
import com.campus.mapper.*;
import com.campus.result.PageResult;
import com.campus.service.CouponService;
import com.campus.service.OrderService;
import com.campus.vo.OrderPaymentVO;
import com.campus.vo.OrderStatisticsVO;
import com.campus.vo.OrderSubmitVO;
import com.campus.vo.OrderVO;
import com.campus.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private EmployeeMapper employeeMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private OrderTrackingMapper orderTrackingMapper;
    @Autowired
    private CouponService couponService;
    @Autowired
    private WebSocketServer webSocketServer;

    private static final DateTimeFormatter NUMBER_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    // ==================================================================
    // 用户端
    // ==================================================================

    @Override
    @Transactional
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();

        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if (addressBook == null || !addressBook.getUserId().equals(userId)) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        ShoppingCart cartQuery = ShoppingCart.builder().userId(userId).build();
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(cartQuery);
        if (shoppingCartList == null || shoppingCartList.isEmpty()) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        Long merchantId = shoppingCartList.get(0).getMerchantId();
        for (ShoppingCart cart : shoppingCartList) {
            if (!merchantId.equals(cart.getMerchantId())) {
                throw new ShoppingCartBusinessException(MessageConstant.DIFFERENT_MERCHANT);
            }
        }

        Merchant merchant = merchantMapper.getById(merchantId);
        if (merchant == null) {
            throw new OrderBusinessException(MessageConstant.MERCHANT_NOT_FOUND);
        }
        if (merchant.getStatus() == null || merchant.getStatus() != 1) {
            throw new OrderBusinessException(MessageConstant.MERCHANT_CLOSED);
        }

        BigDecimal goodsAmount = BigDecimal.ZERO;
        for (ShoppingCart cart : shoppingCartList) {
            goodsAmount = goodsAmount.add(cart.getAmount().multiply(new BigDecimal(cart.getNumber())));
        }

        BigDecimal deliveryFee = merchant.getDeliveryFee() == null ? BigDecimal.ZERO : merchant.getDeliveryFee();
        BigDecimal discount = BigDecimal.ZERO;
        if (ordersSubmitDTO.getCouponId() != null) {
            discount = couponService.calculateDiscount(
                    ordersSubmitDTO.getCouponId(), userId, merchantId, goodsAmount);
        }

        BigDecimal amount = goodsAmount.add(deliveryFee).subtract(discount);
        if (amount.compareTo(new BigDecimal("0.01")) < 0) {
            amount = new BigDecimal("0.01");
        }

        // 扣减库存（菜品），库存不足直接回滚
        for (ShoppingCart cart : shoppingCartList) {
            if (cart.getDishId() != null) {
                int rows = dishMapper.deductStock(cart.getDishId(), cart.getNumber());
                if (rows == 0) {
                    throw new OrderBusinessException(MessageConstant.STOCK_NOT_ENOUGH + "：" + cart.getName());
                }
            }
        }

        User user = userMapper.getById(userId);

        if (ordersSubmitDTO.getPackAmount() == null) {
            ordersSubmitDTO.setPackAmount(0);
        }
        if (ordersSubmitDTO.getTablewareNumber() == null) {
            ordersSubmitDTO.setTablewareNumber(1);
        }
        if (ordersSubmitDTO.getTablewareStatus() == null) {
            ordersSubmitDTO.setTablewareStatus(1);
        }
        if (ordersSubmitDTO.getDeliveryStatus() == null) {
            ordersSubmitDTO.setDeliveryStatus(1);
        }

        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setNumber("CO" + LocalDateTime.now().format(NUMBER_FORMATTER)
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000)));
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setUserId(userId);
        orders.setMerchantId(merchantId);
        orders.setAddressBookId(addressBook.getId());
        orders.setAddress(addressBook.getDetail());
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserName(user == null ? null : user.getName());
        orders.setAmount(amount);
        orders.setDeliveryFee(deliveryFee);
        orders.setDiscountAmount(discount);
        orders.setPackAmount(0);
        if (orders.getEstimatedDeliveryTime() == null) {
            orders.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(40));
        }
        if (orders.getDeliveryStatus() == null) {
            orders.setDeliveryStatus(1);
        }
        if (orders.getTablewareStatus() == null) {
            orders.setTablewareStatus(1);
        }
        orders.setRiderId(null);

        orderMapper.insert(orders);

        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        }
        orderDetailMapper.insertBatch(orderDetailList);

        if (ordersSubmitDTO.getCouponId() != null) {
            couponService.markUsed(ordersSubmitDTO.getCouponId(), userId, orders.getId());
        }

        addTracking(orders.getId(), Orders.PENDING_PAYMENT, "订单已提交，等待支付", "USER", userId);
        shoppingCartMapper.deleteByUserId(userId);

        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .build();
    }

    @Override
    @Transactional
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        Long userId = BaseContext.getCurrentId();
        Orders ordersDB = orderMapper.getByNumberAndUserId(ordersPaymentDTO.getOrderNumber(), userId);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (Orders.PAID.equals(ordersDB.getPayStatus())) {
            throw new OrderBusinessException("该订单已支付");
        }
        if (!Orders.PENDING_PAYMENT.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .payMethod(ordersPaymentDTO.getPayMethod() == null ? 1 : ordersPaymentDTO.getPayMethod())
                .checkoutTime(LocalDateTime.now())
                .build();
        orderMapper.update(orders);

        addTracking(ordersDB.getId(), Orders.TO_BE_CONFIRMED, "支付成功，等待商家接单", "USER", userId);

        Map<String, Object> map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", ordersDB.getId());
        map.put("content", "订单号：" + ordersDB.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));

        return OrderPaymentVO.builder()
                .nonceStr("MOCK")
                .paySign("MOCK")
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000))
                .signType("MOCK")
                .packageStr("prepay_id=mock")
                .build();
    }

    @Override
    public PageResult pageQuery4User(int pageNum, int pageSize, Integer status) {
        PageHelper.startPage(pageNum, pageSize);

        OrdersPageQueryDTO queryDTO = new OrdersPageQueryDTO();
        queryDTO.setUserId(BaseContext.getCurrentId());
        queryDTO.setStatus(status);
        queryDTO.setUserDeleted(0);

        Page<Orders> page = orderMapper.pageQuery(queryDTO);
        List<OrderVO> list = buildOrderVOList(page.getResult(), true);
        return new PageResult(page.getTotal(), list);
    }

    @Override
    public Map<String, Integer> countByUserStatus(Long userId) {
        Map<String, Integer> result = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            result.put(String.valueOf(i), 0);
        }
        List<Map<String, Object>> rows = orderMapper.countByUserStatus(userId);
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object statusObj = row.get("status");
                Object countObj = row.get("count");
                if (statusObj == null || countObj == null) {
                    continue;
                }
                int status = ((Number) statusObj).intValue();
                int count = ((Number) countObj).intValue();
                result.put(String.valueOf(status), count);
            }
        }
        int unfinished = 0;
        for (int i = 1; i <= 4; i++) {
            unfinished += result.getOrDefault(String.valueOf(i), 0);
        }
        result.put("unfinished", unfinished);
        return result;
    }

    @Override
    public void userDeleteOrder(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null || !orders.getUserId().equals(BaseContext.getCurrentId())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Orders update = Orders.builder()
                .id(id)
                .userDeleted(1)
                .build();
        orderMapper.update(update);
    }

    @Override
    public OrderVO details(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Integer role = BaseContext.getRole();
        if (role == null) {
            if (!orders.getUserId().equals(BaseContext.getCurrentId())) {
                throw new OrderBusinessException(MessageConstant.NO_PERMISSION);
            }
        } else if (RoleConstant.isMerchant(role) && !orders.getMerchantId().equals(BaseContext.getMerchantId())) {
            throw new OrderBusinessException(MessageConstant.NO_PERMISSION);
        } else if (RoleConstant.isRider(role)
                && !BaseContext.getCurrentId().equals(orders.getRiderId())) {
            throw new OrderBusinessException(MessageConstant.NO_PERMISSION);
        }

        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailMapper.getByOrderId(id));
        orderVO.setTrackingList(orderTrackingMapper.listByOrderId(id));
        orderVO.setReview(reviewMapper.getByOrderId(id));
        Merchant merchant = merchantMapper.getById(orders.getMerchantId());
        if (merchant != null) {
            orderVO.setMerchantName(merchant.getName());
            orderVO.setMerchantLogo(merchant.getLogo());
        }
        if (orders.getRiderId() != null) {
            Employee rider = employeeMapper.getById(orders.getRiderId());
            if (rider != null) {
                orderVO.setRiderName(rider.getName());
            }
        }
        return orderVO;
    }

    @Override
    @Transactional
    public void userCancelById(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null || !ordersDB.getUserId().equals(BaseContext.getCurrentId())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (ordersDB.getStatus() > Orders.TO_BE_CONFIRMED) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        boolean paid = Orders.PAID.equals(ordersDB.getPayStatus());
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason("用户取消");
        orders.setCancelTime(LocalDateTime.now());
        if (paid) {
            orders.setPayStatus(Orders.REFUND);
        }
        orderMapper.update(orders);

        restoreStock(id);
        userCouponMapper.returnByOrderId(id);
        addTracking(id, Orders.CANCELLED, "用户取消订单" + (paid ? "，支付金额将原路退回" : ""), "USER", BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void repetition(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null || !orders.getUserId().equals(BaseContext.getCurrentId())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);

        shoppingCartMapper.deleteByUserId(BaseContext.getCurrentId());

        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        for (OrderDetail detail : orderDetailList) {
            ShoppingCart cart = new ShoppingCart();
            BeanUtils.copyProperties(detail, cart, "id");
            cart.setUserId(BaseContext.getCurrentId());
            cart.setMerchantId(orders.getMerchantId());
            cart.setCreateTime(LocalDateTime.now());
            shoppingCartList.add(cart);
        }
        shoppingCartMapper.insertBatch(shoppingCartList);
    }

    // ==================================================================
    // 管理端 / 商家端
    // ==================================================================

    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        Integer role = BaseContext.getRole();
        if (RoleConstant.isMerchant(role)) {
            ordersPageQueryDTO.setMerchantId(BaseContext.getMerchantId());
        }
        if (RoleConstant.isRider(role)) {
            ordersPageQueryDTO.setRiderId(BaseContext.getCurrentId());
        }

        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        Page<Orders> page = orderMapper.pageQuery(ordersPageQueryDTO);

        List<OrderVO> orderVOList = new ArrayList<>();
        for (Orders orders : page.getResult()) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            List<OrderDetail> details = orderDetailMapper.getByOrderId(orders.getId());
            orderVO.setOrderDetailList(details);
            orderVO.setOrderDishes(buildOrderDishes(details));
            orderVO.setTrackingList(orderTrackingMapper.listByOrderId(orders.getId()));
            orderVOList.add(orderVO);
        }
        return new PageResult(page.getTotal(), orderVOList);
    }

    @Override
    public OrderStatisticsVO statistics(Long merchantId) {
        Integer role = BaseContext.getRole();
        Long scope = RoleConstant.isMerchant(role) ? BaseContext.getMerchantId() : merchantId;

        OrderStatisticsVO vo = new OrderStatisticsVO();
        vo.setToBeConfirmed(orderMapper.countStatus(Orders.TO_BE_CONFIRMED, scope));
        vo.setConfirmed(orderMapper.countStatus(Orders.CONFIRMED, scope));
        vo.setDeliveryInProgress(orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS, scope));
        vo.setPendingPayment(orderMapper.countStatus(Orders.PENDING_PAYMENT, scope));
        vo.setCompleted(orderMapper.countStatus(Orders.COMPLETED, scope));
        vo.setCancelled(orderMapper.countStatus(Orders.CANCELLED, scope));
        vo.setAll(orderMapper.countStatus(null, scope));
        return vo;
    }

    @Override
    @Transactional
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        Orders ordersDB = orderMapper.getById(ordersConfirmDTO.getId());
        checkMerchantAccess(ordersDB);
        if (!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = Orders.builder()
                .id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED)
                .build();
        orderMapper.update(orders);
        addTracking(ordersDB.getId(), Orders.CONFIRMED, "商家已接单，正在备餐", "MERCHANT", BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) {
        Orders ordersDB = orderMapper.getById(ordersRejectionDTO.getId());
        checkMerchantAccess(ordersDB);
        if (!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setRejectionReason(ordersRejectionDTO.getRejectionReason());
        orders.setCancelTime(LocalDateTime.now());
        if (Orders.PAID.equals(ordersDB.getPayStatus())) {
            orders.setPayStatus(Orders.REFUND);
        }
        orderMapper.update(orders);

        restoreStock(ordersDB.getId());
        userCouponMapper.returnByOrderId(ordersDB.getId());
        addTracking(ordersDB.getId(), Orders.CANCELLED,
                "商家拒单：" + ordersRejectionDTO.getRejectionReason(), "MERCHANT", BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void cancel(OrdersCancelDTO ordersCancelDTO) {
        Orders ordersDB = orderMapper.getById(ordersCancelDTO.getId());
        checkMerchantAccess(ordersDB);
        if (Orders.COMPLETED.equals(ordersDB.getStatus()) || Orders.CANCELLED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(ordersCancelDTO.getCancelReason());
        orders.setCancelTime(LocalDateTime.now());
        if (Orders.PAID.equals(ordersDB.getPayStatus())) {
            orders.setPayStatus(Orders.REFUND);
        }
        orderMapper.update(orders);

        restoreStock(ordersDB.getId());
        userCouponMapper.returnByOrderId(ordersDB.getId());
        addTracking(ordersDB.getId(), Orders.CANCELLED,
                "订单取消：" + ordersCancelDTO.getCancelReason(), "ADMIN", BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void delivery(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        checkMerchantAccess(ordersDB);
        if (!Orders.CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = Orders.builder()
                .id(id)
                .status(Orders.DELIVERY_IN_PROGRESS)
                .build();
        orderMapper.update(orders);
        addTracking(id, Orders.DELIVERY_IN_PROGRESS, "商家已出餐，等待骑手配送", "MERCHANT", BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void complete(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null || !Orders.DELIVERY_IN_PROGRESS.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = Orders.builder()
                .id(id)
                .status(Orders.COMPLETED)
                .deliveryTime(LocalDateTime.now())
                .build();
        orderMapper.update(orders);
        addTracking(id, Orders.COMPLETED, "订单已完成，感谢使用校园外卖", "SYSTEM", null);
    }

    @Override
    public void reminder(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!ordersDB.getUserId().equals(BaseContext.getCurrentId())) {
            throw new OrderBusinessException(MessageConstant.NO_PERMISSION);
        }
        if (ordersDB.getStatus() < Orders.TO_BE_CONFIRMED || ordersDB.getStatus() > Orders.DELIVERY_IN_PROGRESS) {
            throw new OrderBusinessException("当前订单状态不支持催单");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("type", 2);
        map.put("orderId", id);
        map.put("content", "订单号：" + ordersDB.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
        addTracking(id, ordersDB.getStatus(), "用户催单：请尽快配送", "USER", BaseContext.getCurrentId());
    }

    // ==================================================================
    // 配送员
    // ==================================================================

    @Override
    @Transactional
    public void grab(Long id) {
        Long riderId = BaseContext.getCurrentId();
        int rows = orderMapper.grabOrder(id, riderId);
        if (rows == 0) {
            throw new OrderBusinessException("手慢了，该订单已被其他骑手接单");
        }
        addTracking(id, Orders.DELIVERY_IN_PROGRESS, "骑手已接单，正在前往取餐", "RIDER", riderId);
    }

    @Override
    @Transactional
    public void riderComplete(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!BaseContext.getCurrentId().equals(ordersDB.getRiderId())) {
            throw new OrderBusinessException(MessageConstant.NO_PERMISSION);
        }
        if (!Orders.DELIVERY_IN_PROGRESS.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = Orders.builder()
                .id(id)
                .status(Orders.COMPLETED)
                .deliveryTime(LocalDateTime.now())
                .build();
        orderMapper.update(orders);
        addTracking(id, Orders.COMPLETED, "订单已送达，感谢使用校园外卖", "RIDER", BaseContext.getCurrentId());
    }

    @Override
    public void assignRider(Long id, Long riderId) {
        Orders ordersDB = orderMapper.getById(id);
        checkMerchantAccess(ordersDB);
        orderMapper.assignRider(id, riderId);
        Employee rider = employeeMapper.getById(riderId);
        addTracking(id, ordersDB.getStatus(), "已分配骑手：" + (rider == null ? riderId : rider.getName()),
                "ADMIN", BaseContext.getCurrentId());
    }

    @Override
    public List<Orders> riderPool() {
        return orderMapper.riderPool();
    }

    @Override
    public List<Orders> riderMine() {
        return orderMapper.riderOrders(BaseContext.getCurrentId());
    }

    @Override
    @Transactional
    public void cancelTimeout() {
        LocalDateTime time = LocalDateTime.now().minusMinutes(15);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, time);
        if (ordersList == null || ordersList.isEmpty()) {
            return;
        }
        for (Orders orders : ordersList) {
            Orders update = Orders.builder()
                    .id(orders.getId())
                    .status(Orders.CANCELLED)
                    .cancelReason("订单超时未支付，系统自动取消")
                    .cancelTime(LocalDateTime.now())
                    .build();
            orderMapper.update(update);
            restoreStock(orders.getId());
            userCouponMapper.returnByOrderId(orders.getId());
            addTracking(orders.getId(), Orders.CANCELLED, "订单超时未支付，系统自动取消", "SYSTEM", null);
        }
    }

    @Override
    public List<OrderTracking> tracking(Long orderId) {
        return orderTrackingMapper.listByOrderId(orderId);
    }

    // ==================================================================
    // 私有方法
    // ==================================================================

    private void checkMerchantAccess(Orders orders) {
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (RoleConstant.isMerchant(BaseContext.getRole())
                && !orders.getMerchantId().equals(BaseContext.getMerchantId())) {
            throw new OrderBusinessException(MessageConstant.NO_PERMISSION);
        }
    }

    private void restoreStock(Long orderId) {
        List<OrderDetail> details = orderDetailMapper.getByOrderId(orderId);
        if (details == null) {
            return;
        }
        for (OrderDetail detail : details) {
            if (detail.getDishId() != null) {
                dishMapper.restoreStock(detail.getDishId(), detail.getNumber());
            }
        }
    }

    private void addTracking(Long orderId, Integer status, String content, String operatorType, Long operatorId) {
        orderTrackingMapper.insert(OrderTracking.builder()
                .orderId(orderId)
                .status(status)
                .content(content)
                .operatorType(operatorType)
                .operatorId(operatorId)
                .createTime(LocalDateTime.now())
                .build());
    }

    private List<OrderVO> buildOrderVOList(List<Orders> ordersList, boolean withReview) {
        List<OrderVO> list = new ArrayList<>();
        for (Orders orders : ordersList) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            List<OrderDetail> details = orderDetailMapper.getByOrderId(orders.getId());
            orderVO.setOrderDetailList(details);
            orderVO.setOrderDishes(buildOrderDishes(details));
            if (withReview) {
                orderVO.setReview(reviewMapper.getByOrderId(orders.getId()));
            }
            list.add(orderVO);
        }
        return list;
    }

    private String buildOrderDishes(List<OrderDetail> details) {
        StringBuilder builder = new StringBuilder();
        for (OrderDetail detail : details) {
            builder.append(detail.getName()).append("*").append(detail.getNumber()).append(";");
        }
        return builder.toString();
    }
}
