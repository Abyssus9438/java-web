package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.entity.Cart;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.mapper.CartMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {
    @Autowired
    private CartMapper cartMapper;

    public void insertCart(Integer userId, Integer gameId) {
        // 检查是否已经存在
        int count = cartMapper.countByUserIdAndGameId(userId, gameId);
        if (count == 0) {
            cartMapper.insertCart(userId, gameId);
        }
    }

    public List<Game> getAllCartByUserId(@Param("userId") Integer userId) {
        System.out.println(cartMapper.getAllCartByUserId(userId));
        return cartMapper.getAllCartByUserId(userId);
    }

    public void deleteCartItem(Integer userId,Integer gameId) {
        cartMapper.deleteCartById(userId,gameId);
    }
}