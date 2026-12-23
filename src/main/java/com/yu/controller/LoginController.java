package com.yu.controller;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.StpUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class LoginController {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    @Value("${sharefile.admin-username}")
    private String adminUsername;
    @Value("${sharefile.admin-password-hash}")
    private String adminPasswordHash;
    @Value("${sharefile.guest-username}")
    private String guestUsername;
    @Value("${sharefile.guest-password-hash}")
    private String guestPasswordHash;

    //连续失败锁定：同一账号失败5次锁15分钟
    private static final int MAX_FAIL = 5;
    private static final long LOCK_MILLIS = 15 * 60 * 1000L;
    //value: [失败次数, 锁定截止时间, 最近一次失败时间]
    private final Map<String, long[]> failMap = new ConcurrentHashMap<>();

    @GetMapping("/login")
    public String loginPage() {
        if (StpUtil.isLogin()) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(String username, String password, Model model) {
        if (isLocked(username)) {
            model.addAttribute("msg", "失败次数过多，请15分钟后再试");
            return "login";
        }
        if (checkUser(username, password)) {
            failMap.remove(username);
            StpUtil.login(username);
            LOGGER.info("账号{}登录成功", username);
            return "redirect:/";
        }
        recordFailure(username);
        model.addAttribute("msg", "用户名或密码错误");
        return "login";
    }

    @GetMapping("/logout")
    public String logout() {
        StpUtil.logout();
        return "redirect:/login";
    }

    private boolean checkUser(String username, String password) {
        if (adminUsername.equals(username)) {
            return BCrypt.checkpw(password, adminPasswordHash);
        }
        if (guestUsername.equals(username)) {
            return BCrypt.checkpw(password, guestPasswordHash);
        }
        return false;
    }

    private boolean isLocked(String username) {
        long[] fail = failMap.get(username);
        return fail != null && fail[1] > System.currentTimeMillis();
    }

    private void recordFailure(String username) {
        long now = System.currentTimeMillis();
        failMap.compute(username, (k, v) -> {
            long[] fail = v;
            if (fail == null) {
                fail = new long[]{0, 0, 0};
            }
            //距上次失败超过锁定时长则重新计数
            if (now - fail[2] > LOCK_MILLIS) {
                fail[0] = 0;
            }
            fail[0]++;
            fail[2] = now;
            if (fail[0] >= MAX_FAIL) {
                fail[1] = now + LOCK_MILLIS;
                fail[0] = 0;
                LOGGER.warn("账号{}连续登录失败{}次，锁定15分钟", k, MAX_FAIL);
            }
            return fail;
        });
    }
}
