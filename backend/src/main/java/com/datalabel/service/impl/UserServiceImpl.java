package com.datalabel.service.impl;

import com.datalabel.common.JwtTokenUtil;
import com.datalabel.common.ResultCode;
import com.datalabel.dto.LoginDTO;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.dto.RegisterDTO;
import com.datalabel.dto.UserUpdateDTO;
import com.datalabel.entity.User;
import com.datalabel.enums.RoleEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.UserService;
import com.datalabel.vo.LoginVO;
import com.datalabel.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Override
    @Transactional
    public LoginVO login(LoginDTO dto) {
        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        String token = jwtTokenUtil.generateToken(userDetails);
        UserVO userVO = convertToVO(user);

        return new LoginVO(token, userVO);
    }

    @Override
    @Transactional
    public UserVO register(RegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setCreditScore(100);
        user.setStatus(1);
        user.setTotalTaskCount(0);
        user.setAvgAccuracy(0.0);

        user = userRepository.save(user);
        return convertToVO(user);
    }

    @Override
    public UserVO getCurrentUser() {
        User user = getCurrentUserEntity();
        return convertToVO(user);
    }

    @Override
    @Transactional
    public UserVO updateUser(UserUpdateDTO dto) {
        User user = getCurrentUserEntity();

        if (StringUtils.hasText(dto.getRealName())) {
            user.setRealName(dto.getRealName());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }
        if (StringUtils.hasText(dto.getPhone())) {
            user.setPhone(dto.getPhone());
        }
        if (StringUtils.hasText(dto.getAvatar())) {
            user.setAvatar(dto.getAvatar());
        }
        if (StringUtils.hasText(dto.getSkills())) {
            user.setSkills(dto.getSkills());
        }
        if (dto.getExperienceLevel() != null) {
            user.setExperienceLevel(dto.getExperienceLevel());
        }

        user = userRepository.save(user);
        return convertToVO(user);
    }

    @Override
    public Page<UserVO> listUsers(PageQueryDTO dto, RoleEnum role) {
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Specification<User> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (role != null) {
                predicates.add(criteriaBuilder.equal(root.get("role"), role));
            }

            if (StringUtils.hasText(dto.getKeyword())) {
                String keyword = "%" + dto.getKeyword() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("username"), keyword),
                        criteriaBuilder.like(root.get("realName"), keyword),
                        criteriaBuilder.like(root.get("email"), keyword)
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<User> userPage = userRepository.findAll(spec, pageable);
        return userPage.map(this::convertToVO);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        return convertToVO(user);
    }

    @Override
    public List<UserVO> getAnnotatorsBySkills(String skill) {
        Specification<User> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("role"), RoleEnum.ANNOTATOR));
            predicates.add(criteriaBuilder.equal(root.get("status"), 1));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        List<User> annotators = userRepository.findAll(spec);

        return annotators.stream()
                .filter(user -> {
                    if (!StringUtils.hasText(skill)) {
                        return true;
                    }
                    if (!StringUtils.hasText(user.getSkills())) {
                        return false;
                    }
                    return user.getSkills().toLowerCase().contains(skill.toLowerCase());
                })
                .sorted(Comparator.comparingInt(this::calculateSkillMatchScore).reversed()
                        .thenComparing(User::getCreditScore, Comparator.reverseOrder())
                        .thenComparing(User::getAvgAccuracy, Comparator.reverseOrder()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateCreditScore(Long userId, Integer scoreDelta) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        Integer newScore = user.getCreditScore() + scoreDelta;
        if (newScore < 0) {
            newScore = 0;
        }
        if (newScore > 100) {
            newScore = 100;
        }
        user.setCreditScore(newScore);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUserPerformance(Long userId, Double accuracy) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        Integer currentTaskCount = user.getTotalTaskCount() != null ? user.getTotalTaskCount() : 0;
        Double currentAvgAccuracy = user.getAvgAccuracy() != null ? user.getAvgAccuracy() : 0.0;

        Double newAvgAccuracy = (currentAvgAccuracy * currentTaskCount + accuracy) / (currentTaskCount + 1);

        user.setTotalTaskCount(currentTaskCount + 1);
        user.setAvgAccuracy(newAvgAccuracy);
        userRepository.save(user);
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        User principal = (User) authentication.getPrincipal();
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
    }

    private int calculateSkillMatchScore(User user) {
        if (!StringUtils.hasText(user.getSkills())) {
            return 0;
        }
        return user.getSkills().split(",").length;
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
