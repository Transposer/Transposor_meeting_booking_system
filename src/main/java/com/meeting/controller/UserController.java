package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.User;
import com.meeting.service.UserService;
import com.meeting.util.JwtUtil; // 添加JwtUtil导入
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Map;
import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil; // 注入JwtUtil

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        try {
            String username = loginData.get("username");
            String password = loginData.get("password");

            Map<String, Object> result = userService.login(username, password);
            return Result.success("登录成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody User user) {
        try {
            userService.register(user);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            // 使用JWT工具类正确解析token
            String tokenWithoutBearer = token.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(tokenWithoutBearer);
            User user = userService.getUserByUsername(username);
            if (user != null) {
                user.setPassword(null); // 不返回密码
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 初始化管理员账号（仅用于开发环境）
     */
    @PostMapping("/init-admin")
    public Result<String> initAdmin() {
        try {
            userService.initAdminAccount();
            return Result.success("管理员账号初始化成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 重置管理员密码为123456（仅用于开发环境）
     */
    @PostMapping("/reset-admin-password")
    public Result<String> resetAdminPassword() {
        try {
            userService.resetAdminPassword();
            return Result.success("管理员密码重置成功，新密码：123456");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户列表（管理员）
     */
    @GetMapping("/list")
    public Result<List<User>> getUserList() {
        try {
            List<User> users = userService.list();
            // 不返回密码
            users.forEach(user -> user.setPassword(null));
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户状态（管理员）
     */
    @PutMapping("/update-status")
    public Result<String> updateUserStatus(@RequestBody Map<String, Object> statusData) {
        try {
            Long userId = Long.valueOf(statusData.get("id").toString());
            Integer status = Integer.valueOf(statusData.get("status").toString());

            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            user.setStatus(status);
            userService.updateById(user);

            String action = status == 1 ? "启用" : "禁用";
            return Result.success("用户" + action + "成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update-info")
    public Result<String> updateUserInfo(@RequestBody Map<String, String> userInfo,
            @RequestHeader("Authorization") String token) {
        try {
            // 使用JWT工具类正确解析token
            String tokenWithoutBearer = token.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(tokenWithoutBearer);
            User currentUser = userService.getUserByUsername(username);
            if (currentUser == null) {
                return Result.error("用户不存在");
            }

            String realName = userInfo.get("realName");
            String email = userInfo.get("email");
            String phone = userInfo.get("phone");

            userService.updateUserInfo(currentUser.getId(), realName, email, phone);
            return Result.success("个人信息更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/change-password")
    public Result<String> changePassword(@RequestBody Map<String, String> passwordData,
            @RequestHeader("Authorization") String token) {
        try {
            // 使用JWT工具类正确解析token
            String tokenWithoutBearer = token.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(tokenWithoutBearer);
            User currentUser = userService.getUserByUsername(username);
            if (currentUser == null) {
                return Result.error("用户不存在");
            }

            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");

            userService.changePassword(currentUser.getId(), oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息（包含完整信息）
     */
    @GetMapping("/current")
    public Result<User> getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            // 使用JWT工具类正确解析token
            String tokenWithoutBearer = token.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(tokenWithoutBearer);
            User user = userService.getUserByUsername(username);
            if (user != null) {
                user.setPassword(null); // 不返回密码
                return Result.success(user);
            } else {
                return Result.error("用户不存在");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}