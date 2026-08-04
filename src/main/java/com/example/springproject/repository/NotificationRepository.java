package com.example.springproject.repository;

import com.example.springproject.model.NotificationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationMessage, Long> {
    List<NotificationMessage> findTop50ByOrderByCreatedAtDesc();
}
