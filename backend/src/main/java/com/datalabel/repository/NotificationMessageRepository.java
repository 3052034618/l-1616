package com.datalabel.repository;

import com.datalabel.entity.NotificationMessage;
import com.datalabel.enums.MessageTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationMessageRepository extends JpaRepository<NotificationMessage, Long>, JpaSpecificationExecutor<NotificationMessage> {

    List<NotificationMessage> findByUserId(Long userId);

    List<NotificationMessage> findByUserIdAndIsRead(Long userId, Boolean isRead);

    List<NotificationMessage> findByUserIdAndType(Long userId, MessageTypeEnum type);

    long countByUserIdAndIsRead(Long userId, Boolean isRead);
}
