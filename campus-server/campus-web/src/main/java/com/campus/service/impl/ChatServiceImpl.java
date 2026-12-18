package com.campus.service.impl;

import com.campus.constant.RoleConstant;
import com.campus.dto.ChatSendDTO;
import com.campus.entity.ChatMessage;
import com.campus.entity.Orders;
import com.campus.exception.BaseException;
import com.campus.mapper.ChatMapper;
import com.campus.mapper.OrderMapper;
import com.campus.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatMapper chatMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public List<ChatMessage> listForUser(Long userId) {
        return chatMapper.listForUser(userId);
    }

    @Override
    public List<ChatMessage> listForEmployee(Long employeeId, Integer role, Long merchantId) {
        if (RoleConstant.isMerchant(role)) {
            return chatMapper.listForMerchant(merchantId);
        }
        if (RoleConstant.isRider(role)) {
            return chatMapper.listForRider(employeeId);
        }
        return chatMapper.listForAdmin();
    }

    @Override
    @Transactional
    public void sendFromUser(Long userId, ChatSendDTO sendDTO) {
        Orders order = requireOrder(sendDTO.getOrderId());
        if (!userId.equals(order.getUserId())) {
            throw new BaseException("无权操作该订单");
        }
        String receiverRole = sendDTO.getReceiverRole() == null
                ? "" : sendDTO.getReceiverRole().trim().toUpperCase();
        Long receiverId;
        if ("MERCHANT".equals(receiverRole)) {
            receiverId = order.getMerchantId();
        } else if ("RIDER".equals(receiverRole)) {
            receiverId = order.getRiderId();
            if (receiverId == null) {
                throw new BaseException("骑手还未接单，暂时无法联系骑手");
            }
        } else {
            throw new BaseException("不支持的联系人类型");
        }
        if (receiverId == null) {
            throw new BaseException("商家信息不存在");
        }
        save(order.getId(), "USER", userId, receiverRole, receiverId, sendDTO);
    }

    @Override
    @Transactional
    public void sendFromEmployee(Long employeeId, Integer role, Long merchantId, ChatSendDTO sendDTO) {
        Orders order = requireOrder(sendDTO.getOrderId());
        String senderRole;
        if (RoleConstant.isMerchant(role)) {
            if (!merchantId.equals(order.getMerchantId())) {
                throw new BaseException("无权操作该订单");
            }
            senderRole = "MERCHANT";
        } else if (RoleConstant.isRider(role)) {
            if (!employeeId.equals(order.getRiderId())) {
                throw new BaseException("无权操作该订单");
            }
            senderRole = "RIDER";
        } else {
            senderRole = "ADMIN";
        }
        save(order.getId(), senderRole, employeeId, "USER", order.getUserId(), sendDTO);
    }

    @Override
    public void deleteMessage(Long employeeId, Integer role, Long merchantId, Long messageId) {
        ChatMessage message = requireMessage(messageId);
        assertCanModify(message, employeeId, role, merchantId);
        chatMapper.softDelete(messageId);
    }

    @Override
    public void recallMessage(Long employeeId, Integer role, Long merchantId, Long messageId) {
        ChatMessage message = requireMessage(messageId);
        assertCanModify(message, employeeId, role, merchantId);
        chatMapper.recall(messageId);
    }

    @Override
    public void deleteConversation(Long employeeId, Integer role, Long merchantId, Long orderId) {
        Orders order = requireOrder(orderId);
        if (RoleConstant.isAdmin(role)) {
            chatMapper.deleteAdminConversation(orderId);
            return;
        }
        if (RoleConstant.isMerchant(role)) {
            if (!merchantId.equals(order.getMerchantId())) {
                throw new BaseException("无权操作该订单");
            }
            chatMapper.deleteMerchantConversation(orderId, merchantId);
            return;
        }
        if (RoleConstant.isRider(role)) {
            if (!employeeId.equals(order.getRiderId())) {
                throw new BaseException("无权操作该订单");
            }
            chatMapper.deleteRiderConversation(orderId, employeeId);
            return;
        }
        throw new BaseException("无权操作该会话");
    }

    @Override
    public void deleteUserMessage(Long userId, Long messageId) {
        ChatMessage message = requireMessage(messageId);
        assertUserCanModify(message, userId);
        chatMapper.softDelete(messageId);
    }

    @Override
    public void recallUserMessage(Long userId, Long messageId) {
        ChatMessage message = requireMessage(messageId);
        assertUserCanModify(message, userId);
        chatMapper.recall(messageId);
    }

    @Override
    public void deleteUserConversation(Long userId, Long orderId, String peerRole) {
        Orders order = requireOrder(orderId);
        if (!userId.equals(order.getUserId())) {
            throw new BaseException("无权操作该订单");
        }
        String role = peerRole == null ? "" : peerRole.trim().toUpperCase();
        if ("MERCHANT".equals(role)) {
            chatMapper.deleteUserMerchantConversation(orderId, userId);
            return;
        }
        if ("RIDER".equals(role)) {
            chatMapper.deleteUserRiderConversation(orderId, userId);
            return;
        }
        throw new BaseException("不支持的联系人类型");
    }

    @Override
    public void markUserRead(Long userId, Long orderId, String peerRole) {
        String role = peerRole == null ? "" : peerRole.trim().toUpperCase();
        if ("MERCHANT".equals(role) || "RIDER".equals(role)) {
            chatMapper.markUserPeerRead(userId, orderId, role);
        }
    }

    @Override
    public void markEmployeeRead(Long employeeId, Integer role, Long merchantId, Long orderId) {
        if (RoleConstant.isAdmin(role)) {
            chatMapper.markAdminOrderRead(orderId);
        } else if (RoleConstant.isMerchant(role)) {
            chatMapper.markMerchantOrderRead(orderId, merchantId);
        } else if (RoleConstant.isRider(role)) {
            chatMapper.markRiderOrderRead(orderId, employeeId);
        }
    }

    @Override
    public int unreadForUser(Long userId) {
        return chatMapper.countUserUnread(userId);
    }

    @Override
    public int unreadForEmployee(Long employeeId, Integer role, Long merchantId) {
        if (RoleConstant.isMerchant(role)) {
            return chatMapper.countMerchantUnread(merchantId);
        }
        if (RoleConstant.isRider(role)) {
            return chatMapper.countRiderUnread(employeeId);
        }
        return chatMapper.countAdminUnread();
    }

    private Orders requireOrder(Long orderId) {
        if (orderId == null) {
            throw new BaseException("订单不能为空");
        }
        Orders order = orderMapper.getById(orderId);
        if (order == null) {
            throw new BaseException("订单不存在");
        }
        return order;
    }

    private ChatMessage requireMessage(Long messageId) {
        ChatMessage message = messageId == null ? null : chatMapper.getById(messageId);
        if (message == null || Integer.valueOf(1).equals(message.getIsDeleted())) {
            throw new BaseException("消息不存在或已删除");
        }
        return message;
    }

    private void assertCanModify(ChatMessage message, Long employeeId, Integer role, Long merchantId) {
        if (RoleConstant.isAdmin(role)) {
            return;
        }
        Orders order = requireOrder(message.getOrderId());
        if (RoleConstant.isMerchant(role)) {
            if (!merchantId.equals(order.getMerchantId())
                    || !"MERCHANT".equals(message.getSenderRole())) {
                throw new BaseException("只能操作自己发送的消息");
            }
            return;
        }
        if (RoleConstant.isRider(role)) {
            if (!employeeId.equals(order.getRiderId())
                    || !"RIDER".equals(message.getSenderRole())) {
                throw new BaseException("只能操作自己发送的消息");
            }
            return;
        }
        throw new BaseException("无权操作该消息");
    }

    private void assertUserCanModify(ChatMessage message, Long userId) {
        Orders order = requireOrder(message.getOrderId());
        if (!userId.equals(order.getUserId())
                || !"USER".equals(message.getSenderRole())
                || !userId.equals(message.getSenderId())) {
            throw new BaseException("只能操作自己发送的消息");
        }
    }

    private void save(Long orderId, String senderRole, Long senderId,
                      String receiverRole, Long receiverId, ChatSendDTO sendDTO) {
        String type = "IMAGE".equalsIgnoreCase(sendDTO.getMessageType()) ? "IMAGE" : "TEXT";
        String text = sendDTO.getContent() == null ? "" : sendDTO.getContent().trim();
        String image = sendDTO.getImage() == null ? "" : sendDTO.getImage().trim();
        if ("IMAGE".equals(type)) {
            if (image.isEmpty() || !image.startsWith("/upload/")) {
                throw new BaseException("图片消息地址不合法");
            }
            text = "";
        } else {
            if (text.isEmpty()) {
                throw new BaseException("消息内容不能为空");
            }
            if (text.length() > 500) {
                throw new BaseException("消息内容不能超过 500 字");
            }
            image = "";
        }
        ChatMessage message = ChatMessage.builder()
                .orderId(orderId)
                .senderRole(senderRole)
                .senderId(senderId)
                .receiverRole(receiverRole)
                .receiverId(receiverId)
                .content(text)
                .messageType(type)
                .image(image.isEmpty() ? null : image)
                .isRead(0)
                .createTime(LocalDateTime.now())
                .build();
        chatMapper.insert(message);
    }
}
