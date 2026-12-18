package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DishStockDTO implements Serializable {

    private Long id;

    private Integer stock;

    private Integer warningStock;
}
