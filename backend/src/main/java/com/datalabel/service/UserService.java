package com.datalabel.service;

import com.datalabel.dto.LoginDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.RegisterDTO;
import com.datalabel.dto.UserUpdateDTO;
import com.datalabel.enums.RoleEnum;
import com.datalabel.vo.LoginVO;
import com.datalabel.vo.UserVO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UserService {

    LoginVO login(LoginDTO dto);

    UserVO register(RegisterDTO dto);

    UserVO getCurrentUser();

    UserVO updateUser(UserUpdateDTO dto);

    Page<UserVO> listUsers(PageQueryDTO dto, RoleEnum role);

    UserVO getUserById(Long id);

    List<UserVO> getAnnotatorsBySkills(String skill);

    void updateCreditScore(Long userId, Integer scoreDelta);

    void updateUserPerformance(Long userId, Double accuracy);
}
