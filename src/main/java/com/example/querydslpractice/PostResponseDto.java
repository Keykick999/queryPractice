package com.example.querydslpractice;

import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class PostResponseDto {
    private Long postId;
    private String title;
    private String authorName;
    private String categoryName;
    private String tags;       // 여러 태그는 ", "로 구분
    private LocalDateTime createdAt;

    @QueryProjection
    public PostResponseDto(Long postId, String title, String authorName, String categoryName, String tags, LocalDateTime createdAt){
        this.postId = postId;
        this.title = title;
        this.authorName = authorName;
        this.categoryName = categoryName;
        this.tags = tags;
        this.createdAt = createdAt;
    }
}