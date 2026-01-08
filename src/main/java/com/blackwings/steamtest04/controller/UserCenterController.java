package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.dto.LoginResponseDTO;
import com.blackwings.steamtest04.dto.RegisterDTO;
import com.blackwings.steamtest04.dto.UpdateDTO;
import com.blackwings.steamtest04.entity.Account;
import com.blackwings.steamtest04.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Controller
public class UserCenterController {

    @Autowired
    private AccountService accountService;

    @PostMapping("/api/updateProfile")
    public ResponseEntity<Map<String, Object>> updateProfileWithFile(
            @ModelAttribute UpdateDTO updateDTO,
            @org.springframework.web.bind.annotation.RequestParam(value = "avatar", required = false) MultipartFile avatarFile,
            HttpSession session,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        // 检查用户是否登录
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "用户未登录");
            return ResponseEntity.status(401).body(response);
        }

        try {
            // 更新用户信息，包含头像文件
            boolean updateResult = accountService.updateUserInfo(userId, updateDTO, avatarFile);

            if (updateResult) {
                // 获取更新后的用户信息
                Account updatedAccount = accountService.findById(userId);

                // 构建返回的用户信息
                LoginResponseDTO.UserInfo userInfo = buildUserInfo(updatedAccount, request);

                response.put("success", true);
                response.put("message", "个人信息更新成功");
                response.put("user", userInfo);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user_center")
    public String userCenter(HttpSession session, Model model, HttpServletRequest request) {
        // 检查用户是否登录
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            System.out.println("未登录！！！");
            // 如果未登录，重定向到首页
            return "redirect:/";
        }

        try {
            // 根据用户ID获取完整的用户信息
            Account account = accountService.findById(userId);
            if (account == null) {
                return "redirect:/";
            }

            System.out.println(account.getCreatedTime());

            // 构建完整的用户信息对象（包含头像URL等）
            LoginResponseDTO.UserInfo userInfo = buildUserInfo(account, request);

            // 将用户信息添加到模型中，供页面使用
            model.addAttribute("user", userInfo);

            // 调试信息
            System.out.println("用户中心 - 用户ID: " + userId);
            System.out.println("用户中心 - 用户名: " + userInfo.getUsername());
            System.out.println("用户中心 - 头像URL: " + userInfo.getAvatar());
            System.out.println(userInfo.getCreatedTime());

            return "user_center"; // 返回用户中心页面
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/";
        }
    }

    /**
     * 构建用户信息对象
     */
    private LoginResponseDTO.UserInfo buildUserInfo(Account account, HttpServletRequest request) {
        // 构建正确的头像URL
        String avatarUrl = buildAvatarUrl(account.getAvatar(), request);

        String createdTimeStr = account.getCreatedTime() != null ?
                account.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "未知";

        return new LoginResponseDTO.UserInfo(
                account.getId(),
                account.getUsername(),
                account.getName() != null ? account.getName() : account.getUsername(),
                account.getEmail(),
                avatarUrl,
                account.getPhone(),
                account.getAddress(),
                account.getCity(),
                account.getState(),
                createdTimeStr  // 使用格式化后的字符串
        );
    }

    /**
     * 构建头像URL
     */
    private String buildAvatarUrl(String avatarPath, HttpServletRequest request) {
        if (avatarPath == null || avatarPath.isEmpty()) {
            return null;
        }

        // 如果已经是完整URL，直接返回
        if (avatarPath.startsWith("http")) {
            return avatarPath;
        }

        // 构建完整的URL
        String baseUrl = getBaseUrl(request);
        return baseUrl + avatarPath;
    }

    /**
     * 获取应用基础URL
     */
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme(); // http 或 https
        String serverName = request.getServerName(); // 域名
        int serverPort = request.getServerPort(); // 端口

        // 构建基础URL
        String baseUrl = scheme + "://" + serverName;

        // 如果是默认端口，则省略
        if (("http".equals(scheme) && serverPort != 80) ||
                ("https".equals(scheme) && serverPort != 443)) {
            baseUrl += ":" + serverPort;
        }

        return baseUrl;
    }
}