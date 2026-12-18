package com.campus.service;

import com.campus.dto.DishDTO;
import com.campus.dto.DishPageQueryDTO;
import com.campus.dto.DishStockDTO;
import com.campus.entity.Dish;
import com.campus.result.PageResult;
import com.campus.vo.DishVO;

import java.util.List;

public interface DishService {

    void saveWithFlavor(DishDTO dishDTO);

    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    void deleteBatch(List<Long> ids);

    DishVO getByIdWithFlavor(Long id);

    void updateWithFlavor(DishDTO dishDTO);

    void startOrStop(Integer status, Long id);

    List<Dish> list(Long categoryId);

    List<DishVO> listWithFlavor(Dish dish);

    /**
     * 修改库存与预警阈值
     */
    void updateStock(DishStockDTO stockDTO);

    /**
     * 库存预警列表
     */
    List<Dish> lowStock(Long merchantId);

    /**
     * 库存预警数量
     */
    Integer countLowStock(Long merchantId);
}
