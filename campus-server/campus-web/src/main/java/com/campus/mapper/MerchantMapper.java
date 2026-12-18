package com.campus.mapper;

import com.github.pagehelper.Page;
import com.campus.dto.MerchantPageQueryDTO;
import com.campus.entity.Merchant;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MerchantMapper {

    /**
     * 分页查询商家（附带近30天销量）
     */
    @Select("<script>" +
            "select m.*, (select count(*) from orders o where o.merchant_id = m.id and o.order_time &gt;= date_sub(now(), interval 30 day)) as monthSales " +
            "from merchant m " +
            "<where>" +
            "m.deleted = 0 " +
            "<if test='name != null and name != \"\"'> and m.name like concat('%',#{name},'%') </if>" +
            "<if test='status != null'> and m.status = #{status} </if>" +
            "</where> order by m.sort asc, m.id asc" +
            "</script>")
    Page<Merchant> pageQuery(MerchantPageQueryDTO merchantPageQueryDTO);

    /**
     * 用户端商家列表（只显示营业中的商家）
     */
    @Select("select m.*, (select count(*) from orders o where o.merchant_id = m.id and o.order_time >= date_sub(now(), interval 30 day)) as monthSales " +
            "from merchant m where m.status = 1 and m.deleted = 0 order by m.sort asc, m.id asc")
    List<Merchant> listOpen();

    /**
     * 全部商家（管理端下拉框）
     */
    @Select("select * from merchant where deleted = 0 order by sort asc, id asc")
    List<Merchant> listAll();

    @Select("select m.*, (select count(*) from orders o where o.merchant_id = m.id and o.order_time >= date_sub(now(), interval 30 day)) as monthSales " +
            "from merchant m where m.id = #{id} and m.deleted = 0")
    Merchant getById(Long id);

    @Insert("insert into merchant (name, logo, description, address, phone, business_hours, delivery_fee, min_amount, rating, status, sort, create_time, update_time) " +
            "values (#{name}, #{logo}, #{description}, #{address}, #{phone}, #{businessHours}, #{deliveryFee}, #{minAmount}, #{rating}, #{status}, #{sort}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Merchant merchant);

    @Update("<script>update merchant <set>" +
            "<if test='name != null'> name = #{name},</if>" +
            "<if test='logo != null'> logo = #{logo},</if>" +
            "<if test='description != null'> description = #{description},</if>" +
            "<if test='address != null'> address = #{address},</if>" +
            "<if test='phone != null'> phone = #{phone},</if>" +
            "<if test='businessHours != null'> business_hours = #{businessHours},</if>" +
            "<if test='deliveryFee != null'> delivery_fee = #{deliveryFee},</if>" +
            "<if test='minAmount != null'> min_amount = #{minAmount},</if>" +
            "<if test='status != null'> status = #{status},</if>" +
            "<if test='deleted != null'> deleted = #{deleted},</if>" +
            "<if test='sort != null'> sort = #{sort},</if>" +
            "update_time = now()" +
            "</set> where id = #{id}</script>")
    void update(Merchant merchant);

    @Update("update merchant set status = #{status}, update_time = now() where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 根据评价重新计算商家评分
     */
    @Update("update merchant set rating = #{rating} where id = #{id}")
    void updateRating(@Param("id") Long id, @Param("rating") java.math.BigDecimal rating);

    @Select("select count(id) from merchant where deleted = 0")
    Integer countAll();

    @Select("select count(id) from merchant where status = 1 and deleted = 0")
    Integer countOpen();

    @Select("select * from merchant where name = #{name}")
    Merchant getByName(String name);

    @Delete("delete from merchant where id = #{id}")
    void deleteById(Long id);
}
