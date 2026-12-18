package com.campus.service;

import com.campus.vo.BusinessDataVO;
import com.campus.vo.DashboardVO;
import com.campus.vo.DishOverViewVO;
import com.campus.vo.OrderOverViewVO;
import com.campus.vo.SetmealOverViewVO;
import java.time.LocalDateTime;

public interface WorkspaceService {

    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    OrderOverViewVO getOrderOverView();

    DishOverViewVO getDishOverView();

    SetmealOverViewVO getSetmealOverView();

    /**
     * 首页数据概览（可按商家过滤）
     */
    DashboardVO getDashboard(Long merchantId);
}
