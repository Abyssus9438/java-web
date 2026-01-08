package com.blackwings.steamtest04.dto;

import org.springframework.web.multipart.MultipartFile;

public class RegisterDTO {
    private String username;
    private String password;
    private String name;
    private String phone;
    private MultipartFile avatar;
    private String captcha;

    // 构造器
    public RegisterDTO() {}

    // Getter和Setter
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public MultipartFile getAvatar() { return avatar; }
    public void setAvatar(MultipartFile avatar) { this.avatar = avatar; }
    
    public String getCaptcha() { return captcha; }
    public void setCaptcha(String captcha) { this.captcha = captcha; }
}