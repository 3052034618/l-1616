package com.datalabel.service.impl;

import com.datalabel.common.ResultCode;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.entity.NotificationMessage;
import com.datalabel.entity.User;
import com.datalabel.enums.MessageTypeEnum;
import com.datalabel.exception.BusinessException;
import com.datalabel.repository.NotificationMessageRepository;
import com.datalabel.repository.UserRepository;
import com.datalabel.service.NotificationService;
import com.datalabel.vo.NotificationVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMessageRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Page<NotificationVO> listNotifications(PageQueryDTO dto, Boolean isRead) {
        User currentUser = getCurrentUserEntity();
        Pageable pageable = PageRequest.of(
                dto.getPageNum() - 1,
                dto.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Specification<NotificationMessage> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("userId"), currentUser.getId()));

            if (isRead != null) {
                predicates.add(criteriaBuilder.equal(root.get("isRead"), isRead));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<NotificationMessage> page = notificationRepository.findAll(spec, pageable);
        return page.map(this::convertToVO);
    }

    @Override
    public List<NotificationVO> getUnreadNotifications() {
        User currentUser = getCurrentUserEntity();
        List<NotificationMessage> messages = notificationRepository.findByUserIdAndIsRead(currentUser.getId(), false);
        return messages.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public long countUnread() {
        User currentUser = getCurrentUserEntity();
        return notificationRepository.countByUserIdAndIsRead(currentUser.getId(), false);
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        NotificationMessage message = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND));
        User currentUser = getCurrentUserEntity();
        if (!message.getUserId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        message.setIsRead(true);
        message.setReadTime(LocalDateTime.now());
        notificationRepository.save(message);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = getCurrentUserEntity();
        List<NotificationMessage> messages = notificationRepository.findByUserIdAndIsRead(currentUser.getId(), false);
        LocalDateTime now = LocalDateTime.now();
        for (NotificationMessage message : messages) {
            message.setIsRead(true);
            message.setReadTime(now);
        }
        notificationRepository.saveAll(messages);
    }

    @Override
    @Transactional
    public void sendNotification(Long userId, MessageTypeEnum type, String title, String content, Long relatedId) {
        NotificationMessage message = new NotificationMessage();
        message.setUserId(userId);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setIsRead(false);
        notificationRepository.save(message);
    }

    @Override
    public NotificationVO convertToVO(NotificationMessage message) {
        NotificationVO vo = new NotificationVO();
        BeanUtils.copyProperties(message, vo);
        if (message.getType() != null) {
            vo.setTypeDesc(message.getType().getDesc());
        }
        return vo;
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
}
