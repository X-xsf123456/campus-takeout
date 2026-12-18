package com.campus.service;

import com.campus.dto.MerchantDTO;
import com.campus.dto.MerchantPageQueryDTO;
import com.campus.entity.Merchant;
import com.campus.result.PageResult;

import java.util.List;

public interface MerchantService {

    PageResult pageQuery(MerchantPageQueryDTO queryDTO);

    List<Merchant> listOpen();

    List<Merchant> listAll();

    Merchant getById(Long id);

    void save(MerchantDTO merchantDTO);

    void update(MerchantDTO merchantDTO);

    void updateStatus(Long id, Integer status);

    void deleteMerchant(Long id);

    void deleteMerchants(List<Long> ids);
}
