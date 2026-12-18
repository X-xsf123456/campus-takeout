package com.campus.mapper;

import com.github.pagehelper.Page;
import com.campus.dto.CouponPageQueryDTO;
import com.campus.entity.Coupon;
import com.campus.vo.CouponVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CouponMapper {

    @Select("<script>" +
            "select c.*, m.name as merchantName from coupon c left join merchant m on c.merchant_id = m.id " +
            "<where>" +
            "<if test='name != null and name != \"\"'> and c.name like concat('%',#{name},'%') </if>" +
            "<if test='type != null'> and c.type = #{type} </if>" +
            "<if test='status != null'> and c.status = #{status} </if>" +
            "</where> order by c.create_time desc" +
            "</script>")
    Page<CouponVO> pageQuery(CouponPageQueryDTO couponPageQueryDTO);

    /**
     * 用户可领取的优惠券（进行中）
     */
    @Select("<script>" +
            "select c.*, m.name as merchantName, " +
            "(select count(*) from user_coupon uc where uc.coupon_id = c.id and uc.user_id = #{userId}) as userReceivedCount " +
            "from coupon c left join merchant m on c.merchant_id = m.id " +
            "where c.status = 1 and c.start_time &lt;= now() and c.end_time &gt; now() and c.received &lt; c.total " +
            "order by c.id asc" +
            "</script>")
    List<CouponVO> listAvailable(@Param("userId") Long userId);

    @Select("select * from coupon where id = #{id}")
    Coupon getById(Long id);

    @Insert("insert into coupon (name, type, amount, min_amount, total, received, per_limit, merchant_id, start_time, end_time, status, description, create_time, update_time) " +
            "values (#{name}, #{type}, #{amount}, #{minAmount}, #{total}, #{received}, #{perLimit}, #{merchantId}, #{startTime}, #{endTime}, #{status}, #{description}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Coupon coupon);

    @Update("<script>update coupon <set>" +
            "<if test='name != null'> name = #{name},</if>" +
            "<if test='type != null'> type = #{type},</if>" +
            "<if test='amount != null'> amount = #{amount},</if>" +
            "<if test='minAmount != null'> min_amount = #{minAmount},</if>" +
            "<if test='total != null'> total = #{total},</if>" +
            "<if test='perLimit != null'> per_limit = #{perLimit},</if>" +
            "<if test='merchantId != null'> merchant_id = #{merchantId},</if>" +
            "<if test='startTime != null'> start_time = #{startTime},</if>" +
            "<if test='endTime != null'> end_time = #{endTime},</if>" +
            "<if test='status != null'> status = #{status},</if>" +
            "<if test='description != null'> description = #{description},</if>" +
            "update_time = now()" +
            "</set> where id = #{id}</script>")
    void update(Coupon coupon);

    @Update("update coupon set status = #{status}, update_time = now() where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 原子增加领取数量，超过总量则失败
     */
    @Update("update coupon set received = received + 1 where id = #{id} and received < total")
    int incrementReceived(Long id);

    @Update("update coupon set received = received - 1 where id = #{id} and received > 0")
    void decrementReceived(Long id);

    /**
     * 某用户已领取某券的数量
     */
    @Select("select count(*) from user_coupon where user_id = #{userId} and coupon_id = #{couponId}")
    Integer countUserReceived(@Param("userId") Long userId, @Param("couponId") Long couponId);

    @Delete("delete from coupon where id = #{id}")
    void deleteById(@Param("id") Long id);

    @Delete("delete from user_coupon where coupon_id = #{couponId}")
    void deleteUserCoupons(@Param("couponId") Long couponId);
}
