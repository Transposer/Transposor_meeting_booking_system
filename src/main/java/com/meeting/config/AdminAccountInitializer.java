package com.meeting.config;

import com.meeting.entity.User;
import com.meeting.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminAccountInitializer.class);

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        try {
            User admin = userService.getUserByUsername("admin");
            if (admin == null) {
                logger.info("初始化管理员账号...");
                userService.initAdminAccount();
                logger.info("管理员账号创建完成");
            } else {
                logger.info("管理员账号已存在，重置为默认密码...");
                userService.resetAdminPassword();
                logger.info("管理员密码重置完成");
            }
        } catch (Exception e) {
            logger.error("初始化管理员账号失败: {}", e.getMessage());
        }
    }
}
