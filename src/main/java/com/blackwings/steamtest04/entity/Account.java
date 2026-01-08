package com.blackwings.steamtest04.entity;

import java.time.LocalDateTime;

public class Account {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String email;
    private String address;
    private String city;
    private String state;
    private String phone;
    private String avatar; // 新增头像字段
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer status;

    // 构造器
    public Account() {}

    public Account(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter和Setter方法
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }

    public LocalDateTime getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(LocalDateTime updatedTime) { this.updatedTime = updatedTime; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}