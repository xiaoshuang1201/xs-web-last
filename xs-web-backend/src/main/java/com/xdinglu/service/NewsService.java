package com.xdinglu.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xdinglu.dto.NewsRequest;
import com.xdinglu.entity.News;
import com.xdinglu.mapper.NewsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsMapper newsMapper;

    public List<News> findAll() {
        return newsMapper.selectList(
                Wrappers.<News>lambdaQuery().orderByDesc(News::getPublishedAt));
    }

    public News findById(Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new RuntimeException("新闻不存在");
        }
        return news;
    }

    public News create(NewsRequest request) {
        News news = new News();
        news.setTitle(request.getTitle());
        news.setSummary(request.getSummary());
        news.setContent(request.getContent());
        news.setCoverUrl(request.getCoverUrl());
        news.setPublishedAt(request.getPublishedAt() != null
                ? request.getPublishedAt() : LocalDateTime.now());
        newsMapper.insert(news);
        return news;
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
        newsMapper.updateById(news);
        return news;
    }

    public void delete(Long id) {
        newsMapper.deleteById(id);
    }
}
