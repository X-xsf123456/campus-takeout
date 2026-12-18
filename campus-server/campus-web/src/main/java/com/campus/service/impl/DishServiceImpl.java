package com.campus.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.constant.MessageConstant;
import com.campus.constant.RoleConstant;
import com.campus.constant.StatusConstant;
import com.campus.context.BaseContext;
import com.campus.dto.DishDTO;
import com.campus.dto.DishPageQueryDTO;
import com.campus.dto.DishStockDTO;
import com.campus.entity.Dish;
import com.campus.entity.DishFlavor;
import com.campus.entity.Setmeal;
import com.campus.exception.BaseException;
import com.campus.exception.DeletionNotAllowedException;
import com.campus.mapper.DishFlavorMapper;
import com.campus.mapper.DishMapper;
import com.campus.mapper.SetmealDishMapper;
import com.campus.mapper.SetmealMapper;
import com.campus.result.PageResult;
import com.campus.service.DishService;
import com.campus.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 商家账号只能操作自己商家的数据
     */
    private Long scopeMerchant(Long requested) {
        if (RoleConstant.isMerchant(BaseContext.getRole())) {
            Long merchantId = BaseContext.getMerchantId();
            if (merchantId == null) {
                throw new BaseException(MessageConstant.NO_PERMISSION);
            }
            return merchantId;
        }
        return requested;
    }

    private void checkOwner(Dish dish) {
        if (dish == null) {
            throw new BaseException("菜品不存在");
        }
        if (RoleConstant.isMerchant(BaseContext.getRole())
                && !dish.getMerchantId().equals(BaseContext.getMerchantId())) {
            throw new BaseException(MessageConstant.NO_PERMISSION);
        }
    }

    @Override
    @Transactional
    public void saveWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dish.setMerchantId(scopeMerchant(dishDTO.getMerchantId()));
        if (dish.getMerchantId() == null) {
            throw new BaseException("请选择所属商家");
        }
        if (dish.getStock() == null) {
            dish.setStock(0);
        }
        if (dish.getWarningStock() == null) {
            dish.setWarningStock(10);
        }
        dish.setSold(0);
        if (dish.getStatus() == null) {
            dish.setStatus(StatusConstant.ENABLE);
        }

        dishMapper.insert(dish);

        Long dishId = dish.getId();
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(dishFlavor -> dishFlavor.setDishId(dishId));
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        dishPageQueryDTO.setMerchantId(scopeMerchant(dishPageQueryDTO.getMerchantId()));
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            checkOwner(dish);
            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }

        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
        if (setmealIds != null && !setmealIds.isEmpty()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }

        for (Long id : ids) {
            dishMapper.deleteById(id);
            dishFlavorMapper.deleteByDishId(id);
        }
    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
        Dish dish = dishMapper.getById(id);
        checkOwner(dish);

        List<DishFlavor> dishFlavors = dishFlavorMapper.getByDishId(id);

        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(dishFlavors);
        return dishVO;
    }

    @Override
    @Transactional
    public void updateWithFlavor(DishDTO dishDTO) {
        Dish exist = dishMapper.getById(dishDTO.getId());
        checkOwner(exist);

        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dish.setMerchantId(null);
        dishMapper.update(dish);

        dishFlavorMapper.deleteByDishId(dishDTO.getId());

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(dishFlavor -> dishFlavor.setDishId(dishDTO.getId()));
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    @Override
    @Transactional
    public void startOrStop(Integer status, Long id) {
        Dish exist = dishMapper.getById(id);
        checkOwner(exist);

        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(dish);

        if (status == StatusConstant.DISABLE) {
            List<Long> dishIds = new ArrayList<>();
            dishIds.add(id);
            List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(dishIds);
            if (setmealIds != null && !setmealIds.isEmpty()) {
                for (Long setmealId : setmealIds) {
                    Setmeal setmeal = Setmeal.builder()
                            .id(setmealId)
                            .status(StatusConstant.DISABLE)
                            .build();
                    setmealMapper.update(setmeal);
                }
            }
        }
    }

    @Override
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .merchantId(scopeMerchant(null))
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.list(dish);
    }

    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        dish.setMerchantId(scopeMerchant(dish.getMerchantId()));
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();
        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d, dishVO);
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());
            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }
        return dishVOList;
    }

    @Override
    public void updateStock(DishStockDTO stockDTO) {
        Dish dish = dishMapper.getById(stockDTO.getId());
        checkOwner(dish);
        if (stockDTO.getStock() == null || stockDTO.getStock() < 0) {
            throw new BaseException("库存数量不能小于 0");
        }
        Integer warningStock = stockDTO.getWarningStock() == null
                ? dish.getWarningStock() : stockDTO.getWarningStock();
        dishMapper.updateStock(stockDTO.getId(), stockDTO.getStock(), warningStock);
    }

    @Override
    public List<Dish> lowStock(Long merchantId) {
        return dishMapper.lowStockList(scopeMerchant(merchantId), false);
    }

    @Override
    public Integer countLowStock(Long merchantId) {
        return dishMapper.countLowStock(scopeMerchant(merchantId));
    }
}
