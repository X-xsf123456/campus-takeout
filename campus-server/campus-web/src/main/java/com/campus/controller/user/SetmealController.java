package com.campus.controller.user;

import com.campus.constant.StatusConstant;
import com.campus.entity.Setmeal;
import com.campus.result.Result;
import com.campus.service.SetmealService;
import com.campus.vo.DishItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * C端套餐浏览
 */
@RestController("userSetmealController")
@RequestMapping("/user/setmeal")
@Api(tags = "C端-套餐浏览接口")
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    @GetMapping("/list")
    @ApiOperation("根据商家/分类查询套餐")
    public Result<List<Setmeal>> list(Long merchantId, Long categoryId) {
        Setmeal setmeal = new Setmeal();
        setmeal.setCategoryId(categoryId);
        setmeal.setMerchantId(merchantId);
        setmeal.setStatus(StatusConstant.ENABLE);
        return Result.success(setmealService.list(setmeal));
    }

    @GetMapping("/dish/{id}")
    @ApiOperation("根据套餐id查询包含的菜品列表")
    public Result<List<DishItemVO>> dishList(@PathVariable("id") Long id) {
        return Result.success(setmealService.getDishItemById(id));
    }
}
