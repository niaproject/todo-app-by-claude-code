package com.example.app.service;

import com.example.app.dto.request.TodoRequest;
import com.example.app.dto.response.PageResponse;
import com.example.app.dto.response.TodoResponse;
import com.example.app.entity.TodoCategory;
import com.example.app.entity.TodoPriority;
import org.springframework.data.domain.Pageable;

public interface TodoService {

    PageResponse<TodoResponse> findAll(Long userId, TodoCategory category, TodoPriority priority,
                                       Boolean completed, Long tagId, Pageable pageable);

    TodoResponse findById(Long userId, Long todoId);

    TodoResponse create(Long userId, TodoRequest request);

    TodoResponse update(Long userId, Long todoId, TodoRequest request);

    void delete(Long userId, Long todoId);

    TodoResponse toggleComplete(Long userId, Long todoId);
}
