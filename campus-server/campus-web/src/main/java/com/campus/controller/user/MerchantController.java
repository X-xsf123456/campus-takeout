package com.campus.controller.user;

import com.campus.entity.Merchant;
import com.campus.result.Result;
import com.campus.service.MerchantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * C端商家浏览
 */
@RestController("userMerchantController")
@RequestMapping("/user/merchant")
@Api(tags = "C端-商家浏览接口")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @GetMapping("/list")
    @ApiOperation("营业中的商家列表")
    public Result<List<Merchant>> list() {
        return Result.success(merchantService.listOpen());
    }

    @GetMapping("/{id}")
    @ApiOperation("商家详情")
    public Result<Merchant> detail(@PathVariable Long id) {
        return Result.success(merchantService.getById(id));
    }
}
