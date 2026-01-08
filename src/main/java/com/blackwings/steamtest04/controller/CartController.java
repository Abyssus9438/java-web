package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.service.CartService;
import com.blackwings.steamtest04.service.SystemLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CartController {

    @Autowired
    CartService cartService;

    @Autowired
    SystemLogService systemLogService;

    @GetMapping("/cart")
    public String cart(HttpSession session) {
        // 检查用户是否登录
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            // 如果未登录，重定向到首页
            return "redirect:/";
        }
        return "cart";
    }

    @GetMapping("/api/cart")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCart(HttpSession session) {
        System.out.println(11111111);
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            List<Game> cartItems = cartService.getAllCartByUserId(userId);
            response.put("success", true);
            response.put("cartItems", cartItems);
            System.out.println(cartItems);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取购物车失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("api/cart/add")
    public ResponseEntity<Map<String, Object>> addCart(@RequestBody Map<String, Object> requestData, HttpSession session, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            // 获取商品ID
            Integer gameId = null;
            Object productIdObj = requestData.get("productId");
            Object gameIdObj = requestData.get("gameId");

            // 支持两种参数名：productId 或 gameId
            if (productIdObj != null) {
                if (productIdObj instanceof Integer) {
                    gameId = (Integer) productIdObj;
                } else if (productIdObj instanceof String) {
                    gameId = Integer.parseInt((String) productIdObj);
                }
            } else if (gameIdObj != null) {
                if (gameIdObj instanceof Integer) {
                    gameId = (Integer) gameIdObj;
                } else if (gameIdObj instanceof String) {
                    gameId = Integer.parseInt((String) gameIdObj);
                }
            }

            if (gameId == null) {
                response.put("success", false);
                response.put("message", "商品ID不能为空");
                return ResponseEntity.ok(response);
            }

            // 调用服务层添加购物车
            cartService.insertCart(userId, gameId);
            
            // 记录添加到购物车日志
            String username = getUsernameFromSession(session);
            String ip = getClientIpAddress(request);
            systemLogService.logAddToCart(userId, username, gameId, ip);

            response.put("success", true);
            response.put("message", "商品已成功加入购物车");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "加入购物车失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 从Session中获取用户名
     */
    private String getUsernameFromSession(HttpSession session) {
        Object userObj = session.getAttribute("user");
        if (userObj != null && userObj instanceof com.blackwings.steamtest04.dto.LoginResponseDTO.UserInfo) {
            com.blackwings.steamtest04.dto.LoginResponseDTO.UserInfo userInfo = 
                (com.blackwings.steamtest04.dto.LoginResponseDTO.UserInfo) userObj;
            return userInfo.getUsername();
        }
        return "UnknownUser";
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    // 批量加入购物车
    @PostMapping("api/cart/batch-add")
    public ResponseEntity<Map<String, Object>> batchAddToCart(@RequestBody Map<String, Object> requestData, HttpSession session, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            @SuppressWarnings("unchecked")
            java.util.List<Integer> gameIds = (java.util.List<Integer>) requestData.get("gameIds");

            if (gameIds == null || gameIds.isEmpty()) {
                response.put("success", false);
                response.put("message", "请选择要加入购物车的商品");
                return ResponseEntity.ok(response);
            }

            int successCount = 0;
            for (Integer gameId : gameIds) {
                try {
                    cartService.insertCart(userId, gameId);
                    successCount++;
                    
                    // 记录添加到购物车日志
                    String username = getUsernameFromSession(session);
                    String ip = getClientIpAddress(request);
                    systemLogService.logAddToCart(userId, username, gameId, ip);
                } catch (Exception e) {
                    // 单个商品添加失败，继续处理其他商品
                    System.err.println("添加商品到购物车失败: " + gameId + ", 错误: " + e.getMessage());
                }
            }

            response.put("success", true);
            response.put("message", "成功将 " + successCount + " 件商品加入购物车");
            response.put("successCount", successCount);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "批量加入购物车失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    @DeleteMapping("/api/cart/delete/{gameId}")
    public ResponseEntity<Map<String, Object>> deleteCartItem(
            @PathVariable Integer gameId,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            // 调用服务层删除单个商品
            cartService.deleteCartItem(userId, gameId);
            response.put("success", true);
            response.put("message", "商品移除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "移除失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}