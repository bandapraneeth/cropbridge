package com.cropbridge.repository;

import com.cropbridge.entity.Notification;
import com.cropbridge.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("select n from Notification n where n.targetUser is null or n.targetUser = :user "
            + "order by n.createdAt desc")
    List<Notification> findForUser(@Param("user") User user, Pageable pageable);

    List<Notification> findTop20ByOrderByCreatedAtDesc();
}
