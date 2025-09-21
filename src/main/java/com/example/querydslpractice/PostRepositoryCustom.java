package com.example.querydslpractice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PostRepositoryCustom {
    Page<PostResponseDto> searchPosts(
            Long authorId,
            Long categoryId,
            List<String> tagNames,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);
}
