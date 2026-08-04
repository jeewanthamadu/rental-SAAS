package com.example.springproject.repository;

import com.example.springproject.model.WebsiteContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WebsiteContentRepository extends JpaRepository<WebsiteContent, Long> {
    Optional<WebsiteContent> findBySectionKey(String sectionKey);
    List<WebsiteContent> findByContentType(String contentType);
    List<WebsiteContent> findByActiveTrueOrderByDisplayOrderAsc();
}
