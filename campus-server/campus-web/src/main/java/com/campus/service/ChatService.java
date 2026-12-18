package com.campus.service;

import com.campus.dto.ChatSendDTO;
import com.campus.entity.ChatMessage;

import java.util.List;

public interface ChatService {

    List<ChatMessage> listForUser(Long userId);

    List<ChatMessage> listForEmployee(Long employeeId, Integer role, Long merchantId);

    void sendFromUser(Long userId, ChatSendDTO sendDTO);

    void sendFromEmployee(Long employeeId, Integer role, Long merchantId, ChatSendDTO sendDTO);

    void deleteMessage(Long employeeId, Integer role, Long merchantId, Long messageId);

    void recallMessage(Long employeeId, Integer role, Long merchantId, Long messageId);

    void deleteConversation(Long employeeId, Integer role, Long merchantId, Long orderId);

    void deleteUserMessage(Long userId, Long messageId);

    void recallUserMessage(Long userId, Long messageId);

    void deleteUserConversation(Long userId, Long orderId, String peerRole);

    void markUserRead(Long userId, Long orderId, String peerRole);

    void markEmployeeRead(Long employeeId, Integer role, Long merchantId, Long orderId);

    int unreadForUser(Long userId);

    int unreadForEmployee(Long employeeId, Integer role, Long merchantId);
}
