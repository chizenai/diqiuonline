package com.diqiuonline.controller;

import com.diqiuonline.common.Result;
import com.diqiuonline.entity.User;
import com.diqiuonline.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        User user = userService.login(username, password);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String nickname = params.get("nickname");
        User user = userService.register(username, password, nickname);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户名已存在");
    }

    @PostMapping("/selectIdentity")
    public Result<User> selectIdentity(@RequestBody Map<String, Long> params) {
        Long userId = params.get("userId");
        Long identityId = params.get("identityId");
        User user = userService.selectIdentity(userId, identityId);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
}
