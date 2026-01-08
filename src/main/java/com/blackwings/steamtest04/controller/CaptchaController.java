package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.entity.Captcha;
import com.blackwings.steamtest04.service.AccountService;
import com.google.code.kaptcha.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class CaptchaController {

    @Resource(name = "defaultKaptcha")
    private Producer captchaProducer;

    @Autowired
    private AccountService accountService;

    /**
     * 生成验证码
     */
    @GetMapping("/captcha")
    public ResponseEntity<Map<String, Object>> getCaptcha(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 生成验证码文本
            String text = captchaProducer.createText();
            
            // 创建验证码图片
            BufferedImage image = captchaProducer.createImage(text);
            
            // 将图片转换为Base64编码
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(image, "jpg", baos);
            byte[] imageBytes = baos.toByteArray();
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            
            // 将验证码存储到session中
            session.setAttribute("captcha", text.toLowerCase());
            
            response.put("success", true);
            response.put("captcha_image", "data:image/jpg;base64," + base64Image);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "验证码生成失败");
            return ResponseEntity.ok(response);
        }
    }
}