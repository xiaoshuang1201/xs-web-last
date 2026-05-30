package com.xdinglu.service;

import com.xdinglu.dto.NewsRequest;
import com.xdinglu.entity.News;
import com.xdinglu.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsRepository newsRepository;

    public List<News> findAll() {
        return newsRepository.findAllByOrderByPublishedAtDesc();
    }

    public News findById(Long id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("新闻不存在"));
    }

    public News create(NewsRequest request) {
        News news = new News();
        news.setTitle(request.getTitle());
        news.setSummary(request.getSummary());
        news.setContent(request.getContent());
        news.setCoverUrl(request.getCoverUrl());
        news.setPublishedAt(request.getPublishedAt() != null
                ? request.getPublishedAt() : LocalDateTime.now());
        return newsRepository.save(news);
    }

    public News update(Long id, NewsRequest request) {
        News news = findById(id);
        news.setTitle(request.getTitle());
        news.setSummary(request.getSummary());
        news.setContent(request.getContent());
        news.setCoverUrl(request.getCoverUrl());
        if (request.getPublishedAt() != null) {
            news.setPublishedAt(request.getPublishedAt());
        }
        return newsRepository.save(news);
    }

    public void delete(Long id) {
        News news = findById(id);
        newsRepository.delete(news);
    }
}
