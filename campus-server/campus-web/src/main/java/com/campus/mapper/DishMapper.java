package com.campus.mapper;

import com.github.pagehelper.Page;
import com.campus.annotation.AutoFill;
import com.campus.dto.DishPageQueryDTO;
import com.campus.entity.Dish;
import com.campus.enumeration.OperationType;
import com.campus.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 插入菜品数据
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(Dish dish);

    /**
     * 菜品分页查询
     */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据主键查询菜品
     */
    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 根据主键删除菜品数据
     */
    @Delete("delete from dish where id = #{id}")
    void deleteById(Long id);

    /**
     * 根据id动态修改菜品数据
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Dish dish);

    /**
     * 动态条件查询菜品
     */
    List<Dish> list(Dish dish);

    /**
     * 根据套餐id查询菜品
     */
    @Select("select a.* from dish a left join setmeal_dish b on a.id = b.dish_id where b.setmeal_id = #{setmealId}")
    List<Dish> getBySetmealId(Long setmealId);

    /**
     * 根据条件统计菜品数量
     */
    Integer countByMap(Map map);

    /**
     * 扣减库存并累加销量（库存不足时影响行数为0）
     */
    @Update("update dish set stock = stock - #{number}, sold = sold + #{number} where id = #{id} and stock >= #{number}")
    int deductStock(@Param("id") Long id, @Param("number") Integer number);

    /**
     * 取消订单时恢复库存
     */
    @Update("update dish set stock = stock + #{number}, sold = sold - #{number} where id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("number") Integer number);

    /**
     * 修改库存/预警阈值
     */
    @Update("update dish set stock = #{stock}, warning_stock = #{warningStock}, update_time = now() where id = #{id}")
    void updateStock(@Param("id") Long id, @Param("stock") Integer stock, @Param("warningStock") Integer warningStock);

    /**
     * 库存预警列表
     */
    @Select("<script>" +
            "select d.*, m.name as merchantName from dish d left join merchant m on d.merchant_id = m.id " +
            "where d.stock &lt;= d.warning_stock " +
            "<if test='merchantId != null'> and d.merchant_id = #{merchantId} </if>" +
            "<if test='onlyOnSale != null and onlyOnSale'> and d.status = 1 </if>" +
            "order by d.stock asc limit 100" +
            "</script>")
    List<Dish> lowStockList(@Param("merchantId") Long merchantId, @Param("onlyOnSale") Boolean onlyOnSale);

    /**
     * 库存预警数量
     */
    @Select("<script>" +
            "select count(id) from dish where stock &lt;= warning_stock " +
            "<if test='merchantId != null'> and merchant_id = #{merchantId} </if>" +
            "</script>")
    Integer countLowStock(@Param("merchantId") Long merchantId);
}
