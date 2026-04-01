package com.hrms.controller;

import com.hrms.dto.LoginRequest;
import com.hrms.dto.Result;
import com.hrms.entity.User;
import com.hrms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userService.login(request);
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<User> info(@RequestParam Long userId) {
        return userService.findById(userId)
                .map(Result::success)
                .orElse(Result.error(404, "用户不存在"));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
