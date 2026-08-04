package com.example.springproject.repository;

import com.example.springproject.model.HomePageContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HomePageContentRepository extends JpaRepository<HomePageContent, Long> {
    Optional<HomePageContent> findBySectionKey(String sectionKey);
    List<HomePageContent> findBySectionKeyContaining(String sectionKey);
    List<HomePageContent> findByActiveTrue();
    List<HomePageContent> findByActiveTrueOrderByDisplayOrder();
}
