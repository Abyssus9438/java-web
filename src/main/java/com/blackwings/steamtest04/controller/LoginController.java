package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.dto.LoginDTO;
import com.blackwings.steamtest04.dto.LoginResponseDTO;
import com.blackwings.steamtest04.dto.RegisterDTO;
import com.blackwings.steamtest04.entity.Account;
import com.blackwings.steamtest04.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class LoginController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginDTO loginDTO,
                                                  HttpSession session,
                                                  HttpServletRequest request) {
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        String captcha = loginDTO.getCaptcha();

        // 参数验证
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "用户名不能为空")
            );
        }

        if (password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "密码不能为空")
            );
        }
        
        // 验证码验证
        if (captcha == null || captcha.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "验证码不能为空")
            );
        }
        
        // 从session中获取存储的验证码
        String storedCaptcha = (String) session.getAttribute("captcha");
        
        if (storedCaptcha == null) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "验证码已过期，请重新获取")
            );
        }
        
        // 验证验证码（不区分大小写）
        if (!storedCaptcha.equalsIgnoreCase(captcha.trim())) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "验证码错误")
            );
        }
        
        // 验证成功，删除session中的验证码（防止重复使用）
        session.removeAttribute("captcha");

        try {
            // 验证登录
            Account account = accountService.login(username, password);

            if (account != null) {
                // 构建正确的头像URL
                String avatarUrl = buildAvatarUrl(account.getAvatar(), request);

                // 登录成功，创建用户信息对象
                String createdTimeStr = account.getCreatedTime() != null ?
                        account.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "未知";

                LoginResponseDTO.UserInfo userInfo = new LoginResponseDTO.UserInfo(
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

                // 将用户信息存入session
                session.setAttribute("user", userInfo);
                session.setAttribute("userId", account.getId());

                System.out.println("用户登录成功: " + username + ", 头像URL: " + avatarUrl);

                return ResponseEntity.ok(new LoginResponseDTO(
                        true,
                        "登录成功",
                        userInfo
                ));
            } else {
                return ResponseEntity.ok(new LoginResponseDTO(
                        false,
                        "用户名或密码错误"
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(
                    new LoginResponseDTO(false, "系统错误，请稍后重试")
            );
        }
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

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@ModelAttribute RegisterDTO registerDTO, HttpSession session) {
        String username = registerDTO.getUsername();
        String password = registerDTO.getPassword();
        String name = registerDTO.getName();
        String phone = registerDTO.getPhone();
        String captcha = registerDTO.getCaptcha();

        // 参数验证
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "用户名不能为空")
            );
        }

        if (password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "密码不能为空")
            );
        }
        
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "昵称不能为空")
            );
        }
        
        if (phone == null || phone.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "手机号不能为空")
            );
        }
        
        // 验证码验证
        if (captcha == null || captcha.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "验证码不能为空")
            );
        }
        
        // 验证手机号格式
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "手机号格式不正确")
            );
        }
        
        // 从session中获取存储的验证码
        String storedCaptcha = (String) session.getAttribute("captcha");
        
        if (storedCaptcha == null) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "验证码已过期，请重新获取")
            );
        }
        
        // 验证验证码（不区分大小写）
        if (!storedCaptcha.equalsIgnoreCase(captcha.trim())) {
            return ResponseEntity.badRequest().body(
                    new LoginResponseDTO(false, "验证码错误")
            );
        }
        
        // 验证成功，删除session中的验证码（防止重复使用）
        session.removeAttribute("captcha");

        try {
            // 创建账户对象
            Account account = new Account();
            account.setUsername(username);
            account.setPassword(password);
            account.setName(name);
            account.setPhone(phone);

            // 注册用户
            boolean success = accountService.register(account, registerDTO.getAvatar());

            if (success) {
                System.out.println("用户注册成功: " + username);
                return ResponseEntity.ok(new LoginResponseDTO(
                        true,
                        "注册成功"
                ));
            } else {
                return ResponseEntity.ok(new LoginResponseDTO(
                        false,
                        "注册失败"
                ));
            }
        } catch (RuntimeException e) {
            System.err.println("注册失败: " + e.getMessage());
            return ResponseEntity.ok(new LoginResponseDTO(
                    false,
                    e.getMessage()
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(
                    new LoginResponseDTO(false, "系统错误，请稍后重试")
            );
        }
    }

    /**
     * 检查登录状态
     */
    @GetMapping("/checkLogin")
    public ResponseEntity<LoginResponseDTO> checkLogin(HttpSession session,
                                                       HttpServletRequest request) {
        LoginResponseDTO.UserInfo userInfo = (LoginResponseDTO.UserInfo) session.getAttribute("user");

        if (userInfo != null) {
            // 重新构建头像URL，确保是最新的
            if (userInfo.getAvatar() != null && !userInfo.getAvatar().startsWith("http")) {
                String updatedAvatarUrl = buildAvatarUrl(userInfo.getAvatar(), request);
                userInfo.setAvatar(updatedAvatarUrl);
            }

            return ResponseEntity.ok(new LoginResponseDTO(
                    true,
                    "用户已登录",
                    userInfo
            ));
        } else {
            return ResponseEntity.ok(new LoginResponseDTO(
                    false,
                    "用户未登录"
            ));
        }
    }

    /**
     * 用户注销
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "注销成功");
        return ResponseEntity.ok(response);
    }
}