package com.example.app.repository;

import com.example.app.entity.Todo;
import com.example.app.entity.TodoCategory;
import com.example.app.entity.TodoPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    @Query("""
        SELECT DISTINCT t FROM Todo t
        LEFT JOIN t.tags tag
        WHERE t.user.id = :userId
          AND (:category IS NULL OR t.category = :category)
          AND (:priority IS NULL OR t.priority = :priority)
          AND (:completed IS NULL OR t.completed = :completed)
          AND (:tagId IS NULL OR tag.id = :tagId)
        """)
    Page<Todo> findByFilter(
        @Param("userId") Long userId,
        @Param("category") TodoCategory category,
        @Param("priority") TodoPriority priority,
        @Param("completed") Boolean completed,
        @Param("tagId") Long tagId,
        Pageable pageable
    );
}
