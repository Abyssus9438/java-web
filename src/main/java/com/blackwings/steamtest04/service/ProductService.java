package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.entity.Product;
import com.blackwings.steamtest04.mapper.ProductMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductMapper productMapper;

    public List<Product> selectProductByCategoryId(@Param("categoryId") Integer categoryId) {
        return productMapper.selectProductByCategoryId(categoryId);
    }
}
