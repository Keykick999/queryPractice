package com.example.querydslpractice;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PostRepositoryCustomImpl implements PostRepositoryCustom {

    private final JPAQueryFactory queryFactory;
    private final QUser user;
    private final QPost post;
    private final QCategory category;
    private final QTag tag;
    private final QPostTag postTag;



    public PostRepositoryCustomImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
        this.user = QUser.user;
        this.post = QPost.post;
        this.category = QCategory.category;
        this.tag = QTag.tag;
        this.postTag = QPostTag.postTag;
    }


    @Override
    public Page<PostResponseDto> searchPosts(Long authorId, Long categoryId, List<String> tagNames, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        // query 정의
        JPAQuery<PostResponseDto> query = queryFactory
                .select(Projections.constructor(
                        PostResponseDto.class,
                        post.id,
                        post.title,
                        user.name,
                        category.name,
                        Expressions.stringTemplate(
                                "function('group_concat', distinct {0})", tag.name
                        ),
                        post.createdAt
                ))
                .from(post)
                .join(post.author, user)
                .leftJoin(post.category, category)
                .leftJoin(post.postTags, postTag)
                .join(postTag.tag, tag)
                .where(createCondition(authorId, categoryId, tagNames, startDate, endDate))
                .groupBy(post.id);

        // query 실행 결과
        List<PostResponseDto> result = query
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // query 실행 결과 행수
        QUser authorCount = new QUser("authorCount");

        JPAQuery<Long> countQuery = queryFactory
                .select(post.id.countDistinct())
                .from(post)
                .join(post.author, authorCount)  // 새 alias 사용
                .leftJoin(post.postTags, postTag)
                .join(postTag.tag, tag)
                .where(createCondition(authorId, categoryId, tagNames, startDate, endDate));

        long total = Optional.ofNullable(countQuery.fetchOne()).orElse(0L);

        return new PageImpl<>(result, pageable, total);
    }


    public BooleanBuilder createCondition(Long authorId, Long categoryId, List<String> tagNames, LocalDateTime startDate, LocalDateTime endDate) {
        BooleanBuilder builder = new BooleanBuilder();

        if (authorId != null) builder.and(post.author.id.eq(authorId));
        if (categoryId != null) builder.and(post.category.id.eq(categoryId));
        if (tagNames != null && !tagNames.isEmpty()) builder.and(tag.name.in(tagNames));
        if (startDate != null) builder.and(post.createdAt.after(startDate));
        if (endDate != null) builder.and(post.createdAt.before(endDate));

        return builder;
    }
}











