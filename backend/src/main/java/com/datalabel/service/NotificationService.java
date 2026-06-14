package com.datalabel.service;

import com.datalabel.dto.PageQueryDTO;
import com.datalabel.enums.MessageTypeEnum;
import com.datalabel.vo.NotificationVO;
import org.springframework.data.domain.Page;

public interface NotificationService {

    void sendNotification(Long userId, MessageTypeEnum type, String title, String content, Long relatedId);

    Page<NotificationVO> getMyNotifications(PageQueryDTO dto);

    Long getUnreadCount();

    void markAsRead(Long notificationId);

    void markAllAsRead();
}
