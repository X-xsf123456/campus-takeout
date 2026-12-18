package com.campus.service.impl;

import com.campus.constant.MessageConstant;
import com.campus.context.BaseContext;
import com.campus.dto.ShoppingCartDTO;
import com.campus.entity.Dish;
import com.campus.entity.Setmeal;
import com.campus.entity.ShoppingCart;
import com.campus.exception.BaseException;
import com.campus.exception.ShoppingCartBusinessException;
import com.campus.mapper.DishMapper;
import com.campus.mapper.SetmealMapper;
import com.campus.mapper.ShoppingCartMapper;
import com.campus.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        Long userId = BaseContext.getCurrentId();

        Long merchantId;
        Dish dish = null;
        Setmeal setmeal = null;
        if (shoppingCartDTO.getDishId() != null) {
            dish = dishMapper.getById(shoppingCartDTO.getDishId());
            if (dish == null || dish.getStatus() != 1) {
                throw new BaseException("菜品已下架");
            }
            if (dish.getStock() != null && dish.getStock() <= 0) {
                throw new BaseException(MessageConstant.STOCK_NOT_ENOUGH);
            }
            merchantId = dish.getMerchantId();
        } else if (shoppingCartDTO.getSetmealId() != null) {
            setmeal = setmealMapper.getById(shoppingCartDTO.getSetmealId());
            if (setmeal == null || setmeal.getStatus() != 1) {
                throw new BaseException("套餐已下架");
            }
            merchantId = setmeal.getMerchantId();
        } else {
            throw new ShoppingCartBusinessException("请选择菜品或套餐");
        }

        // 一次只能结算同一商家的商品
        ShoppingCart userCart = ShoppingCart.builder().userId(userId).build();
        List<ShoppingCart> carts = shoppingCartMapper.list(userCart);
        for (ShoppingCart cart : carts) {
            if (cart.getMerchantId() != null && !cart.getMerchantId().equals(merchantId)) {
                throw new BaseException(MessageConstant.DIFFERENT_MERCHANT);
            }
        }

        ShoppingCart query = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, query);
        query.setUserId(userId);
        query.setMerchantId(merchantId);

        List<ShoppingCart> list = shoppingCartMapper.list(query);
        if (list != null && !list.isEmpty()) {
            ShoppingCart cart = list.get(0);
            if (dish != null && dish.getStock() != null && cart.getNumber() + 1 > dish.getStock()) {
                throw new BaseException(MessageConstant.STOCK_NOT_ENOUGH);
            }
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.updateNumberById(cart);
            return;
        }

        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(userId);
        shoppingCart.setMerchantId(merchantId);
        if (dish != null) {
            shoppingCart.setName(dish.getName());
            shoppingCart.setImage(dish.getImage());
            shoppingCart.setAmount(dish.getPrice());
        } else {
            shoppingCart.setName(setmeal.getName());
            shoppingCart.setImage(setmeal.getImage());
            shoppingCart.setAmount(setmeal.getPrice());
        }
        shoppingCart.setNumber(1);
        shoppingCart.setCreateTime(LocalDateTime.now());
        shoppingCartMapper.insert(shoppingCart);
    }

    @Override
    public List<ShoppingCart> showShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = ShoppingCart.builder()
                .userId(userId)
                .build();
        return shoppingCartMapper.list(shoppingCart);
    }

    @Override
    public void cleanShoppingCart() {
        shoppingCartMapper.deleteByUserId(BaseContext.getCurrentId());
    }

    @Override
    public void subShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());

        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);

        if (list != null && !list.isEmpty()) {
            shoppingCart = list.get(0);
            Integer number = shoppingCart.getNumber();
            if (number == 1) {
                shoppingCartMapper.deleteById(shoppingCart.getId());
            } else {
                shoppingCart.setNumber(shoppingCart.getNumber() - 1);
                shoppingCartMapper.updateNumberById(shoppingCart);
            }
        }
    }
}
