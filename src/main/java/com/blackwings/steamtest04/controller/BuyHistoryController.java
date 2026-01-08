package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.mapper.CartMapper;
import com.blackwings.steamtest04.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class BuyHistoryController {
    @Autowired
    CartService cartService;

    @GetMapping("/buy_history")
    public String buy_history(HttpSession session) {
        // 检查用户是否登录
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            // 如果未登录，重定向到首页
            return "redirect:/";
        }
        return "buy_history";
    }
}
