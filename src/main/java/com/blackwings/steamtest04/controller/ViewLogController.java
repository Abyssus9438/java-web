package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.dto.GameDTO;
import com.blackwings.steamtest04.dto.ViewLogDTO;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.entity.ViewLog;
import com.blackwings.steamtest04.service.GameService;
import com.blackwings.steamtest04.service.ViewLogService;
import com.blackwings.steamtest04.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ViewLogController {

    @Autowired
    private ViewLogService viewLogService;

    @Autowired
    private SystemLogService systemLogService;

    @PostMapping("/api/log/view")
    public ResponseEntity<Map<String, Object>> viewLog(@RequestBody ViewLogDTO viewLogDTO, HttpServletRequest request) {
        System.out.println("接收到浏览记录请求: " + viewLogDTO);

        Map<String, Object> response = new HashMap<>();

        try {
            boolean result = viewLogService.insertLogView(viewLogDTO);
            if (result) {
                // 记录用户浏览商品日志
                Integer userId = viewLogDTO.getUserId();
                if (userId != null) {
                    // 获取用户名
                    String username = "User_" + userId;
                    String ip = getClientIpAddress(request);
                    systemLogService.logViewGame(userId, username, viewLogDTO.getGameId(), ip);
                }
                
                response.put("success", true);
                response.put("message", "浏览记录保存成功");
                System.out.println("浏览记录保存成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "浏览记录保存失败");
                System.out.println("浏览记录保存失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            System.err.println("保存浏览记录时出错: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "服务器错误: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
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

    @GetMapping("/api/log/get_view")
    public List<ViewLog> getViewLog(@RequestParam int userId) {
        return viewLogService.selectLogView(userId);
    }

    @PostMapping("/api/games/batch")
    public ResponseEntity<List<Game>> getGamesBatch(@RequestBody List<Integer> gameIds) {
        try {
            List<Game> games = new ArrayList<>();
            for (Integer gameId : gameIds) {
                Game game = viewLogService.selectGameById(gameId);
                if (game != null) {
                    games.add(game);
                }
            }
            return ResponseEntity.ok(games);
        } catch (Exception e) {
            System.err.println("批量获取游戏信息时出错: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(new ArrayList<>());
        }
    }

    @DeleteMapping("/api/log/delete_by_id")
    public ResponseEntity<Map<String, Object>> deleteLogById(@RequestParam Integer Id) {
        Map<String, Object> response = new HashMap<>();
        try {
            viewLogService.deleteLogById(Id);
            response.put("success", true);
            response.put("message", "删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("删除浏览记录时出错: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @DeleteMapping("/api/log/delete_all")
    public ResponseEntity<Map<String, Object>> deleteAllLog(@RequestParam Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            viewLogService.deleteAllLog(userId);
            response.put("success", true);
            response.put("message", "清空成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("清空浏览记录时出错: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "清空失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}