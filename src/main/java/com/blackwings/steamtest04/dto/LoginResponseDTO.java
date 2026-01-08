package com.blackwings.steamtest04.dto;

public class LoginResponseDTO {
    private boolean success;
    private String message;
    private UserInfo user;

    // 构造器
    public LoginResponseDTO() {}

    public LoginResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public LoginResponseDTO(boolean success, String message, UserInfo user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    // Getter和Setter
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public UserInfo getUser() { return user; }
    public void setUser(UserInfo user) { this.user = user; }

    public static class UserInfo {
        private Integer id;
        private String username;
        private String name;
        private String email;
        private String avatar;
        private String phone;
        private String address;
        private String city;
        private String state;
        private String createdTime;

        // 构造函数（保持原有参数）
        public UserInfo(Integer id, String username, String name, String email, String avatar,
                        String phone, String address, String city, String state, String createdTime) {
            this.id = id;
            this.username = username;
            this.name = name;
            this.email = email;
            this.avatar = avatar;
            this.phone = phone;
            this.address = address;
            this.city = city;
            this.state = state;
            this.createdTime = createdTime;
        }

        // Getter 和 Setter 方法
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getCreatedTime() { return createdTime; }
        public void setCreatedTime(String createdTime) { this.createdTime = createdTime; }
    }
}