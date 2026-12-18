package com.campus.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.dto.MerchantDTO;
import com.campus.dto.MerchantPageQueryDTO;
import com.campus.entity.Merchant;
import com.campus.exception.BaseException;
import com.campus.mapper.MerchantMapper;
import com.campus.result.PageResult;
import com.campus.service.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public PageResult pageQuery(MerchantPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<Merchant> page = merchantMapper.pageQuery(queryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public List<Merchant> listOpen() {
        return merchantMapper.listOpen();
    }

    @Override
    public List<Merchant> listAll() {
        return merchantMapper.listAll();
    }

    @Override
    public Merchant getById(Long id) {
        return merchantMapper.getById(id);
    }

    @Override
    public void save(MerchantDTO merchantDTO) {
        Merchant exist = merchantMapper.getByName(merchantDTO.getName());
        if (exist != null) {
            throw new BaseException("商家名称已存在");
        }
        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchant.setRating(new BigDecimal("5.0"));
        if (merchant.getStatus() == null) {
            merchant.setStatus(1);
        }
        if (merchant.getSort() == null) {
            merchant.setSort(0);
        }
        if (merchant.getDeliveryFee() == null) {
            merchant.setDeliveryFee(new BigDecimal("2.00"));
        }
        if (merchant.getMinAmount() == null) {
            merchant.setMinAmount(BigDecimal.ZERO);
        }
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        merchantMapper.insert(merchant);
    }

    @Override
    public void update(MerchantDTO merchantDTO) {
        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        merchantMapper.update(merchant);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        merchantMapper.updateStatus(id, status);
    }

    @Override
    public void deleteMerchant(Long id) {
        Merchant merchant = merchantMapper.getById(id);
        if (merchant == null) {
            throw new BaseException("商家不存在");
        }
        // 物理删除，释放商家名称和关联账号
        merchantMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteMerchants(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BaseException("请选择要删除的商家");
        }
        for (Long id : ids) {
            deleteMerchant(id);
        }
    }
}
