package com.campus.controller.user;

import com.campus.constant.StatusConstant;
import com.campus.entity.Dish;
import com.campus.result.Result;
import com.campus.service.DishService;
import com.campus.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C端菜品浏览
 */
@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "C端-菜品浏览接口")
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 查询某商家（或全部商家）起售中的菜品
     */
    @GetMapping("/list")
    @ApiOperation("根据商家/分类查询菜品")
    public Result<List<DishVO>> list(Long merchantId, Long categoryId) {
        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setMerchantId(merchantId);
        dish.setStatus(StatusConstant.ENABLE);
        return Result.success(dishService.listWithFlavor(dish));
    }
}
