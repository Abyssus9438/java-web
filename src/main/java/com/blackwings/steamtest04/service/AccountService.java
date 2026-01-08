package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.dto.UpdateDTO;
import com.blackwings.steamtest04.entity.Account;
import com.blackwings.steamtest04.mapper.AccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AccountService {

    @Autowired
    private AccountMapper accountMapper;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    /**
     * 用户登录验证
     */
    public Account login(String username, String password) {
        try {
            // 对密码进行MD5加密
            String encryptedPassword = encryptPassword(password);
            Account account = accountMapper.findByUsernameAndPassword(username, encryptedPassword);

            if (account == null) {
                // 如果没有找到用户，可能是用户名或密码错误
                System.out.println("登录失败: 用户名或密码错误 - " + username);
            }

            return account;
        } catch (DataAccessException e) {
            System.err.println("数据库访问异常: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("系统错误，请稍后重试", e);
        }
    }

    /**
     * 根据用户名查找用户
     */
    public Account findByUsername(String username) {
        try {
            return accountMapper.findByUsername(username);
        } catch (DataAccessException e) {
            System.err.println("数据库访问异常: " + e.getMessage());
            throw new RuntimeException("系统错误，请稍后重试", e);
        }
    }

    /**
     * 更新用户信息
     */
    public boolean updateUserInfo(Integer userId, UpdateDTO updateDTO, MultipartFile avatarFile) {
        try {
            // 获取当前用户信息
            Account currentAccount = accountMapper.findById(userId);
            if (currentAccount == null) {
                throw new RuntimeException("用户不存在");
            }

            // 验证邮箱唯一性（如果修改了邮箱）
            if (updateDTO.getEmail() != null && !updateDTO.getEmail().isEmpty() &&
                    !updateDTO.getEmail().equals(currentAccount.getEmail())) {
                if (accountMapper.countByEmailExcludingUser(updateDTO.getEmail(), userId) > 0) {
                    throw new RuntimeException("邮箱已被其他用户使用");
                }
            }

            // 验证手机号唯一性（如果修改了手机号）
            if (updateDTO.getPhone() != null && !updateDTO.getPhone().isEmpty() &&
                    !updateDTO.getPhone().equals(currentAccount.getPhone())) {
                if (accountMapper.countByPhoneExcludingUser(updateDTO.getPhone(), userId) > 0) {
                    throw new RuntimeException("手机号已被其他用户使用");
                }
            }

            // 更新基本信息
            currentAccount.setName(updateDTO.getName());
            currentAccount.setEmail(updateDTO.getEmail());
            currentAccount.setPhone(updateDTO.getPhone());
            currentAccount.setAddress(updateDTO.getAddress());
            currentAccount.setCity(updateDTO.getCity());
            currentAccount.setState(updateDTO.getState());
            currentAccount.setUpdatedTime(LocalDateTime.now());

            // 处理头像上传
            if (avatarFile != null && !avatarFile.isEmpty()) {
                String avatarPath = saveAvatar(avatarFile);
                currentAccount.setAvatar(avatarPath);
            }

            // 更新用户信息
            return accountMapper.updateUserInfo(currentAccount) > 0;

        } catch (DataAccessException e) {
            System.err.println("数据库访问异常: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("系统错误，请稍后重试", e);
        } catch (IOException e) {
            System.err.println("文件上传异常: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("头像上传失败", e);
        }
    }

    /**
     * 注册新用户
     */
    public boolean register(Account account, MultipartFile avatarFile) {
        try {
            // 检查用户名是否已存在
            if (accountMapper.countByUsername(account.getUsername()) > 0) {
                throw new RuntimeException("用户名已存在");
            }

            // 检查手机号是否已存在
            if (accountMapper.countByPhone(account.getPhone()) > 0) {
                throw new RuntimeException("手机号已存在");
            }

            // 加密密码
            account.setPassword(encryptPassword(account.getPassword()));

            // 处理头像上传
            if (avatarFile != null && !avatarFile.isEmpty()) {
                String avatarPath = saveAvatar(avatarFile);
                account.setAvatar(avatarPath);
            }

            // 插入新用户
            return accountMapper.insert(account) > 0;
        } catch (DataAccessException e) {
            System.err.println("数据库访问异常: " + e.getMessage());
            throw new RuntimeException("系统错误，请稍后重试", e);
        } catch (IOException e) {
            System.err.println("文件上传异常: " + e.getMessage());
            throw new RuntimeException("头像上传失败", e);
        }
    }

    /**
     * 根据ID查找用户
     */
    public Account findById(Integer id) {
        try {
            return accountMapper.findById(id);
        } catch (DataAccessException e) {
            System.err.println("数据库访问异常: " + e.getMessage());
            throw new RuntimeException("系统错误，请稍后重试", e);
        }
    }

    /**
     * 保存头像文件
     */
    private String saveAvatar(MultipartFile avatarFile) throws IOException {
        // 创建上传目录
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成唯一文件名
        String originalFilename = avatarFile.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + fileExtension;

        // 保存文件
        Path filePath = uploadPath.resolve(filename);
        Files.copy(avatarFile.getInputStream(), filePath);

        // 返回相对路径，前端会构建完整URL
        return "/uploads/" + filename;
    }

    /**
     * 密码加密方法
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 验证密码
     */
    public boolean verifyPassword(String inputPassword, String storedPassword) {
        return encryptPassword(inputPassword).equals(storedPassword);
    }
}