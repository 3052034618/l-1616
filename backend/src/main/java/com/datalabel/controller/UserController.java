package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.UserUpdateDTO;
import com.datalabel.enums.RoleEnum;
import com.datalabel.service.UserService;
import com.datalabel.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<UserVO>> listUsers(
            PageQueryDTO dto,
            @RequestParam(required = false) RoleEnum role) {
        Page<UserVO> page = userService.listUsers(dto, role);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }

    @PutMapping
    public Result<UserVO> updateUser(@Validated @RequestBody UserUpdateDTO dto) {
        UserVO userVO = userService.updateUser(dto);
        return Result.success(userVO);
    }

    @GetMapping("/annotators")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<UserVO>> getAnnotators(@RequestParam(required = false) String skill) {
        List<UserVO> annotators = userService.getAnnotatorsBySkills(skill);
        return Result.success(annotators);
    }

    @GetMapping("/me")
    public Result<UserVO> getCurrentUser() {
        UserVO userVO = userService.getCurrentUser();
        return Result.success(userVO);
    }
}
