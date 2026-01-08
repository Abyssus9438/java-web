// LibraryController.java
package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.dto.GameDTO;
import com.blackwings.steamtest04.dto.LibraryDTO;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.entity.Library;
import com.blackwings.steamtest04.service.GameService;
import com.blackwings.steamtest04.service.LibraryService;
import com.blackwings.steamtest04.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class LibraryController {
    @Autowired
    private LibraryService libraryService;

    @Autowired
    private GameService gameService;
    
    @Autowired
    private SystemLogService systemLogService;

    @GetMapping("/library")
    public String library(HttpSession session) {
        // 检查用户是否登录
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            // 如果未登录，重定向到首页
            return "redirect:/";
        }
        return "library";
    }

    @PostMapping("/api/library/add")
    public ResponseEntity<Map<String,Object>> addLibrary(@RequestBody Map<String, Object> orderData, HttpSession session, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try{
            Integer gameId = Integer.parseInt(orderData.get("productId").toString());
            Integer purchasePrice = Integer.parseInt(orderData.get("purchasePrice").toString());

            LibraryDTO libraryDTO = new LibraryDTO();
            libraryDTO.setUserId(userId);
            libraryDTO.setGameId(gameId);
            libraryDTO.setPurchasePrice(purchasePrice);

            libraryService.addLibrary(libraryDTO);
            
            // 记录订单创建日志
            String username = getUsernameFromSession(session);
            String ip = getClientIpAddress(request);
            systemLogService.logCreateOrder(userId, username, gameId, ip);
            
            response.put("success", true);
            response.put("message", "商品购买成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "购买失败: " + e.getMessage());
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

    // 检查用户是否拥有某个游戏
    @GetMapping("/api/library/check/{gameId}")
    public ResponseEntity<Map<String, Object>> checkGameOwnership(@PathVariable Integer gameId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            response.put("owned", false);
            return ResponseEntity.ok(response);
        }

        try {
            // 检查用户是否已经拥有该游戏
            boolean owned = libraryService.checkGameOwnership(userId, gameId);

            response.put("success", true);
            response.put("owned", owned);
            response.put("message", owned ? "用户已拥有此游戏" : "用户未拥有此游戏");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "检查失败: " + e.getMessage());
            response.put("owned", false);
            return ResponseEntity.ok(response);
        }
    }

    // 获取用户库中的所有游戏
    @GetMapping("/api/library")
    public ResponseEntity<Map<String, Object>> getUserLibrary(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            List<Library> userLibrary = libraryService.getUserLibrary(userId);

            response.put("success", true);
            response.put("library", userLibrary);
            response.put("count", userLibrary.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "获取库信息失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // 获取用户游戏详情（包含游戏信息）
    @GetMapping("/api/user/games")
    public ResponseEntity<Map<String, Object>> getUserGames(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            // 获取用户库中的游戏
            List<Library> userLibrary = libraryService.getUserLibrary(userId);
            List<Map<String, Object>> games = new ArrayList<>();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            for (Library library : userLibrary) {
                try {
                    // 使用 GameService 获取游戏详情
                    GameDTO gameDTO = gameService.findGameById(library.getGameId());

                    Map<String, Object> gameInfo = new HashMap<>();
                    gameInfo.put("id", gameDTO.getId());
                    gameInfo.put("name", gameDTO.getName());
                    gameInfo.put("image", gameDTO.getImg());
                    gameInfo.put("purchasedAt", library.getPurchasedAt() != null ?
                            library.getPurchasedAt().format(formatter) : "未知");
                    gameInfo.put("purchasePrice", library.getPurchasePrice());
                    gameInfo.put("description", gameDTO.getShortDescription());
                    gameInfo.put("introduction", gameDTO.getIntroduction());
                    gameInfo.put("category", gameDTO.getCategoryName());
                    gameInfo.put("productName", gameDTO.getProductName());
                    gameInfo.put("price", gameDTO.getPrice());

                    games.add(gameInfo);
                } catch (Exception e) {
                    // 如果获取游戏详情失败，跳过这个游戏
                    System.err.println("获取游戏详情失败，游戏ID: " + library.getGameId() + ", 错误: " + e.getMessage());
                }
            }

            response.put("success", true);
            response.put("games", games);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "获取游戏信息失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // 获取单个游戏详情
    @GetMapping("/api/game/{gameId}")
    public ResponseEntity<Map<String, Object>> getGameDetails(@PathVariable Integer gameId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        // 检查用户登录状态
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.ok(response);
        }

        try {
            // 检查用户是否拥有该游戏
            boolean owned = libraryService.checkGameOwnership(userId, gameId);
            if (!owned) {
                response.put("success", false);
                response.put("message", "您未拥有此游戏");
                return ResponseEntity.ok(response);
            }

            // 使用 GameService 获取游戏详情
            GameDTO gameDTO = gameService.findGameById(gameId);

            // 获取用户的购买记录
            List<Library> userLibrary = libraryService.getUserLibrary(userId);
            Library purchaseRecord = userLibrary.stream()
                    .filter(lib -> lib.getGameId().equals(gameId))
                    .findFirst()
                    .orElse(null);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            Map<String, Object> gameDetails = new HashMap<>();
            gameDetails.put("id", gameDTO.getId());
            gameDetails.put("name", gameDTO.getName());
            gameDetails.put("image", gameDTO.getImg());
            gameDetails.put("description", gameDTO.getShortDescription());
            gameDetails.put("introduction", gameDTO.getIntroduction());
            gameDetails.put("category", gameDTO.getCategoryName());
            gameDetails.put("productName", gameDTO.getProductName());
            gameDetails.put("price", gameDTO.getPrice());
            gameDetails.put("purchasePrice", purchaseRecord != null ? purchaseRecord.getPurchasePrice() : gameDTO.getPrice());
            gameDetails.put("purchasedAt", purchaseRecord != null && purchaseRecord.getPurchasedAt() != null ?
                    purchaseRecord.getPurchasedAt().format(formatter) : "未知");

            // 模拟一些游戏统计信息（在实际项目中这些应该从数据库获取）
            gameDetails.put("playTime", "0小时"); // 游戏时长
            gameDetails.put("achievements", "0/0"); // 成就进度
            gameDetails.put("lastPlayed", "从未游玩"); // 最后游玩时间

            response.put("success", true);
            response.put("game", gameDetails);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "获取游戏详情失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}