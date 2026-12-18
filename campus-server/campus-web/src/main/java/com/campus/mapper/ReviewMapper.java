package com.campus.mapper;

import com.github.pagehelper.Page;
import com.campus.dto.ReviewPageQueryDTO;
import com.campus.entity.Review;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Mapper
public interface ReviewMapper {

    @Select("<script>" +
            "select r.*, u.name as userName, u.avatar as userAvatar, o.number as orderNumber, m.name as merchantName " +
            "from review r " +
            "left join user u on r.user_id = u.id " +
            "left join orders o on r.order_id = o.id " +
            "left join merchant m on r.merchant_id = m.id " +
            "<where>" +
            "<if test='merchantId != null'> and r.merchant_id = #{merchantId} </if>" +
            "<if test='rating != null'> and r.rating = #{rating} </if>" +
            "<if test='status != null'> and r.status = #{status} </if>" +
            "<if test='replyStatus != null and replyStatus == 0'> and (r.reply is null or trim(r.reply) = '') and (r.reply_images is null or trim(r.reply_images) = '') </if>" +
            "<if test='replyStatus != null and replyStatus == 1'> and ((r.reply is not null and trim(r.reply) != '') or (r.reply_images is not null and trim(r.reply_images) != '')) </if>" +
            "<if test='keyword != null and keyword != \"\"'> and r.content like concat('%',#{keyword},'%') </if>" +
            "<if test='beginTime != null'> and r.create_time &gt;= #{beginTime} </if>" +
            "<if test='endTime != null'> and r.create_time &lt;= #{endTime} </if>" +
            "</where> order by r.create_time desc" +
            "</script>")
    Page<Review> pageQuery(ReviewPageQueryDTO reviewPageQueryDTO);

    @Select("select * from review where order_id = #{orderId}")
    Review getByOrderId(Long orderId);

    @Select("select * from review where id = #{id}")
    Review getById(Long id);

    @Insert("insert into review (order_id, user_id, merchant_id, rating, content, images, status, create_time) " +
            "values (#{orderId}, #{userId}, #{merchantId}, #{rating}, #{content}, #{images}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Review review);

    @Update("update review set reply = #{reply}, reply_images = #{replyImages}, reply_time = #{replyTime} where id = #{id}")
    void reply(@Param("id") Long id, @Param("reply") String reply,
               @Param("replyImages") String replyImages,
               @Param("replyTime") LocalDateTime replyTime);

    @Update("update review set status = #{status} where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("delete from review where id = #{id}")
    void deleteById(@Param("id") Long id);

    @Select("<script>select avg(rating) from review where status = 1 " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if></script>")
    BigDecimal avgRating(@Param("merchantId") Long merchantId);

    @Select("<script>select count(id) from review where 1=1 " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if></script>")
    Integer countByMerchant(@Param("merchantId") Long merchantId);

    @Select("<script>select count(id) from review where rating &lt;= 3 " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if></script>")
    Integer countBadReviews(@Param("merchantId") Long merchantId);

    @Select("<script>select count(*) total, " +
            "sum(case when (reply is null or trim(reply) = '') and (reply_images is null or trim(reply_images) = '') then 1 else 0 end) unreplied, " +
            "sum(case when (reply is not null and trim(reply) != '') or (reply_images is not null and trim(reply_images) != '') then 1 else 0 end) replied " +
            "from review where 1=1 " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if></script>")
    Map<String, Object> replyStats(@Param("merchantId") Long merchantId);
}
