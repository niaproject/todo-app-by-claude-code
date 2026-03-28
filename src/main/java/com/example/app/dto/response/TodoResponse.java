package com.example.app.dto.response;

import com.example.app.entity.Todo;
import com.example.app.entity.TodoCategory;
import com.example.app.entity.TodoPriority;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
public class TodoResponse {

    private final Long id;
    private final String title;
    private final String description;
    private final boolean completed;
    private final TodoCategory category;
    private final TodoPriority priority;
    private final LocalDate dueDate;
    private final Set<String> tags;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public TodoResponse(Todo todo) {
        this.id = todo.getId();
        this.title = todo.getTitle();
        this.description = todo.getDescription();
        this.completed = todo.isCompleted();
        this.category = todo.getCategory();
        this.priority = todo.getPriority();
        this.dueDate = todo.getDueDate();
        this.tags = todo.getTags().stream().map(tag -> tag.getName()).collect(Collectors.toSet());
        this.createdAt = todo.getCreatedAt();
        this.updatedAt = todo.getUpdatedAt();
    }
}
