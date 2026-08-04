package com.example.springproject.service;

import com.example.springproject.model.PageContent;
import com.example.springproject.repository.PageContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PageContentService {
    
    private final PageContentRepository pageContentRepository;
    
    @Autowired
    public PageContentService(PageContentRepository pageContentRepository) {
        this.pageContentRepository = pageContentRepository;
    }
    
    public List<PageContent> getAllPageContent() {
        return pageContentRepository.findAll();
    }
    
    public Optional<PageContent> getPageContentById(Long id) {
        return pageContentRepository.findById(id);
    }
    
    public Optional<PageContent> getPageContentByKey(String pageKey) {
        return pageContentRepository.findByPageKeyAndActiveTrue(pageKey);
    }
    
    public PageContent createPageContent(PageContent pageContent) {
        return pageContentRepository.save(pageContent);
    }
    
    public PageContent updatePageContent(Long id, PageContent pageContent) {
        return pageContentRepository.findById(id)
                .map(existing -> {
                    existing.setPageKey(pageContent.getPageKey());
                    existing.setTitle(pageContent.getTitle());
                    existing.setDescription(pageContent.getDescription());
                    existing.setButtonText(pageContent.getButtonText());
                    existing.setButtonLink(pageContent.getButtonLink());
                    existing.setIconType(pageContent.getIconType());
                    existing.setBackgroundColor(pageContent.getBackgroundColor());
                    existing.setIconColor(pageContent.getIconColor());
                    existing.setFooterText(pageContent.getFooterText());
                    existing.setActive(pageContent.getActive());
                    return pageContentRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("PageContent not found with id: " + id));
    }
    
    public void deletePageContent(Long id) {
        if (!pageContentRepository.existsById(id)) {
            throw new IllegalArgumentException("PageContent not found with id: " + id);
        }
        pageContentRepository.deleteById(id);
    }
}
