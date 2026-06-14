package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.LoginDTO;
import com.datalabel.dto.RegisterDTO;
import com.datalabel.service.UserService;
import com.datalabel.vo.LoginVO;
import com.datalabel.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return Result.success(loginVO);
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Validated @RequestBody RegisterDTO dto) {
        UserVO userVO = userService.register(dto);
        return Result.success(userVO);
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        UserVO userVO = userService.getCurrentUser();
        return Result.success(userVO);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        SecurityContextHolder.clearContext();
        return Result.success();
    }
}
