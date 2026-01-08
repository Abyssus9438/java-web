package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.entity.SystemLog;
import com.blackwings.steamtest04.mapper.SystemLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SystemLogService {
    
    @Autowired
    private SystemLogMapper systemLogMapper;
    
    /**
     * 记录系统日志
     */
    public void logAction(Integer userId, String username, String action, String description, String ip) {
        SystemLog log = new SystemLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setAction(action);
        log.setDescription(description);
        log.setIp(ip);
        log.setCreatedAt(LocalDateTime.now());
        
        try {
            systemLogMapper.insertLog(log);
        } catch (Exception e) {
            // 记录日志失败时，至少在控制台输出错误信息
            System.err.println("记录系统日志失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 记录用户浏览商品日志
     */
    public void logViewGame(Integer userId, String username, Integer gameId, String ip) {
        String action = "VIEW_GAME";
        String description = "用户 " + username + " 浏览了商品 ID: " + gameId;
        logAction(userId, username, action, description, ip);
    }
    
    /**
     * 记录用户添加商品到购物车日志
     */
    public void logAddToCart(Integer userId, String username, Integer gameId, String ip) {
        String action = "ADD_TO_CART";
        String description = "用户 " + username + " 将商品 ID: " + gameId + " 添加到购物车";
        logAction(userId, username, action, description, ip);
    }
    
    /**
     * 记录用户生成订单日志
     */
    public void logCreateOrder(Integer userId, String username, Integer orderId, String ip) {
        String action = "CREATE_ORDER";
        String description = "用户 " + username + " 创建了订单 ID: " + orderId;
        logAction(userId, username, action, description, ip);
    }
}