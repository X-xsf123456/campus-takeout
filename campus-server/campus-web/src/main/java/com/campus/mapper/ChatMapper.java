package com.campus.mapper;

import com.campus.entity.ChatMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ChatMapper {

    @Insert("insert into chat_message (order_id, sender_role, sender_id, receiver_role, receiver_id, content, message_type, image, is_read, create_time) " +
            "values (#{orderId}, #{senderRole}, #{senderId}, #{receiverRole}, #{receiverId}, #{content}, #{messageType}, #{image}, #{isRead}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ChatMessage message);

    String SELECT_BASE = "select c.*, o.number as orderNumber, u.name as userName, u.avatar as userAvatar, " +
            "m.name as merchantName, m.logo as merchantLogo, e.name as riderName, e.avatar as riderAvatar, " +
            "ae.avatar as adminAvatar, o.merchant_id as merchantId, o.rider_id as riderId " +
            "from chat_message c " +
            "join orders o on o.id = c.order_id " +
            "left join user u on u.id = o.user_id " +
            "left join merchant m on m.id = o.merchant_id " +
            "left join employee e on e.id = o.rider_id " +
            "left join employee ae on ae.id = c.sender_id and c.sender_role = 'ADMIN' ";

    @Select(SELECT_BASE + "where o.user_id = #{userId} and c.is_deleted = 0 " +
            "and not (c.deleted_user_merchant = 1 and ((c.sender_role = 'USER' and c.receiver_role = 'MERCHANT') " +
            "or (c.sender_role = 'MERCHANT' and c.receiver_role = 'USER'))) " +
            "and not (c.deleted_user_rider = 1 and ((c.sender_role = 'USER' and c.receiver_role = 'RIDER') " +
            "or (c.sender_role = 'RIDER' and c.receiver_role = 'USER'))) " +
            "order by c.id asc limit 300")
    List<ChatMessage> listForUser(@Param("userId") Long userId);

    @Select(SELECT_BASE + "where o.merchant_id = #{merchantId} and c.is_deleted = 0 and c.deleted_merchant = 0 " +
            "and ((c.sender_role = 'USER' and c.receiver_role = 'MERCHANT' and c.receiver_id = #{merchantId}) " +
            "or (c.sender_role = 'MERCHANT' and c.receiver_role = 'USER')) " +
            "order by c.id asc limit 300")
    List<ChatMessage> listForMerchant(@Param("merchantId") Long merchantId);

    @Select(SELECT_BASE + "where o.rider_id = #{riderId} and c.is_deleted = 0 and c.deleted_rider = 0 " +
            "and ((c.sender_role = 'USER' and c.receiver_role = 'RIDER' and c.receiver_id = #{riderId}) " +
            "or (c.sender_role = 'RIDER' and c.receiver_role = 'USER')) " +
            "order by c.id asc limit 300")
    List<ChatMessage> listForRider(@Param("riderId") Long riderId);

    @Select(SELECT_BASE + "where c.is_deleted = 0 order by c.id asc limit 300")
    List<ChatMessage> listForAdmin();

    @Select("select * from chat_message where id = #{id}")
    ChatMessage getById(@Param("id") Long id);

    @Update("update chat_message set is_read = 1 where receiver_role = 'USER' and receiver_id = #{userId} and is_read = 0 and is_deleted = 0")
    int markUserRead(@Param("userId") Long userId);

    @Update("update chat_message set is_read = 1 where order_id = #{orderId} and receiver_role = 'USER' and receiver_id = #{userId} and is_read = 0 and is_deleted = 0")
    int markUserOrderRead(@Param("userId") Long userId, @Param("orderId") Long orderId);

    @Update("update chat_message set is_read = 1 where order_id = #{orderId} and receiver_role = 'USER' and receiver_id = #{userId} " +
            "and sender_role = #{senderRole} and is_read = 0 and is_deleted = 0")
    int markUserPeerRead(@Param("userId") Long userId, @Param("orderId") Long orderId,
                         @Param("senderRole") String senderRole);

    @Update("update chat_message set is_read = 1 where order_id = #{orderId} and receiver_role = 'MERCHANT' and receiver_id = #{merchantId} and is_read = 0 and is_deleted = 0")
    int markMerchantOrderRead(@Param("orderId") Long orderId, @Param("merchantId") Long merchantId);

    @Update("update chat_message set is_read = 1 where order_id = #{orderId} and receiver_role = 'RIDER' and receiver_id = #{riderId} and is_read = 0 and is_deleted = 0")
    int markRiderOrderRead(@Param("orderId") Long orderId, @Param("riderId") Long riderId);

    @Update("update chat_message set is_admin_read = 1 where order_id = #{orderId} and is_deleted = 0")
    int markAdminOrderRead(@Param("orderId") Long orderId);

    @Update("update chat_message set is_read = 1 where receiver_role = 'MERCHANT' and receiver_id = #{merchantId} and is_read = 0 and is_deleted = 0")
    int markMerchantRead(@Param("merchantId") Long merchantId);

    @Update("update chat_message set is_read = 1 where receiver_role = 'RIDER' and receiver_id = #{riderId} and is_read = 0 and is_deleted = 0")
    int markRiderRead(@Param("riderId") Long riderId);

    @Select("select count(*) from chat_message where receiver_role = 'USER' and receiver_id = #{userId} and is_read = 0 and is_deleted = 0 and is_recalled = 0")
    int countUserUnread(@Param("userId") Long userId);

    @Select("select count(*) from chat_message where receiver_role = 'MERCHANT' and receiver_id = #{merchantId} and is_read = 0 and is_deleted = 0 and is_recalled = 0")
    int countMerchantUnread(@Param("merchantId") Long merchantId);

    @Select("select count(*) from chat_message where receiver_role = 'RIDER' and receiver_id = #{riderId} and is_read = 0 and is_deleted = 0 and is_recalled = 0")
    int countRiderUnread(@Param("riderId") Long riderId);

    @Select("select count(*) from chat_message where is_admin_read = 0 and is_deleted = 0 and is_recalled = 0")
    int countAdminUnread();

    @Update("update chat_message set is_deleted = 1 where id = #{id}")
    int softDelete(@Param("id") Long id);

    @Update("update chat_message set is_recalled = 1, content = '' where id = #{id}")
    int recall(@Param("id") Long id);

    @Update("update chat_message set deleted_merchant = 1 where order_id = #{orderId} and is_deleted = 0 " +
            "and ((sender_role = 'USER' and receiver_role = 'MERCHANT' and receiver_id = #{merchantId}) " +
            "or (sender_role = 'MERCHANT' and receiver_role = 'USER'))")
    int deleteMerchantConversation(@Param("orderId") Long orderId, @Param("merchantId") Long merchantId);

    @Update("update chat_message set deleted_user_merchant = 1 where order_id = #{orderId} and is_deleted = 0 " +
            "and ((sender_role = 'USER' and receiver_role = 'MERCHANT') " +
            "or (sender_role = 'MERCHANT' and receiver_role = 'USER' and receiver_id = #{userId}))")
    int deleteUserMerchantConversation(@Param("orderId") Long orderId, @Param("userId") Long userId);

    @Update("update chat_message set deleted_user_rider = 1 where order_id = #{orderId} and is_deleted = 0 " +
            "and ((sender_role = 'USER' and receiver_role = 'RIDER') " +
            "or (sender_role = 'RIDER' and receiver_role = 'USER' and receiver_id = #{userId}))")
    int deleteUserRiderConversation(@Param("orderId") Long orderId, @Param("userId") Long userId);

    @Update("update chat_message set deleted_rider = 1 where order_id = #{orderId} and is_deleted = 0 " +
            "and ((sender_role = 'USER' and receiver_role = 'RIDER' and receiver_id = #{riderId}) " +
            "or (sender_role = 'RIDER' and receiver_role = 'USER'))")
    int deleteRiderConversation(@Param("orderId") Long orderId, @Param("riderId") Long riderId);

    @Update("update chat_message set is_deleted = 1 where order_id = #{orderId} and is_deleted = 0")
    int deleteAdminConversation(@Param("orderId") Long orderId);
}
