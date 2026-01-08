package com.blackwings.steamtest04.entity;

import java.time.LocalDateTime;

public class Captcha {
    private String id;
    private String code;
    private LocalDateTime expireTime;
    private String type; // 验证码类型：LOGIN, REGISTER, etc.

    // 构造方法
    public Captcha() {}

    public Captcha(String id, String code, int expireSeconds, String type) {
        this.id = id;
        this.code = code;
        this.expireTime = LocalDateTime.now().plusSeconds(expireSeconds);
        this.type = type;
    }

    // getter 和 setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    // 检查验证码是否过期
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expireTime);
    }
}
