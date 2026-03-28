package com.example.app.controller;

import com.example.app.dto.request.TodoRequest;
import com.example.app.dto.response.PageResponse;
import com.example.app.dto.response.TodoResponse;
import com.example.app.entity.TodoCategory;
import com.example.app.entity.TodoPriority;
import com.example.app.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public ResponseEntity<PageResponse<TodoResponse>> findAll(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(required = false) TodoCategory category,
        @RequestParam(required = false) TodoPriority priority,
        @RequestParam(required = false) Boolean completed,
        @RequestParam(required = false) Long tagId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        Long userId = currentUserId(userDetails);
        // 未完了優先 → 期限順 → 優先度順 → 作成日降順
        Pageable pageable = PageRequest.of(page, size, Sort.by(
            Sort.Order.asc("completed"),
            Sort.Order.asc("dueDate").nullsLast(),
            Sort.Order.asc("priority"),
            Sort.Order.desc("createdAt")
        ));
        return ResponseEntity.ok(todoService.findAll(userId, category, priority, completed, tagId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> findById(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(todoService.findById(currentUserId(userDetails), id));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(
        @AuthenticationPrincipal UserDetails userDetails,
        @Valid @RequestBody TodoRequest request
    ) {
        TodoResponse response = todoService.create(currentUserId(userDetails), request);
        return ResponseEntity.created(URI.create("/api/todos/" + response.getId())).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> update(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id,
        @Valid @RequestBody TodoRequest request
    ) {
        return ResponseEntity.ok(todoService.update(currentUserId(userDetails), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        todoService.delete(currentUserId(userDetails), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoResponse> toggleComplete(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(todoService.toggleComplete(currentUserId(userDetails), id));
    }

    private Long currentUserId(UserDetails userDetails) {
        if (userDetails == null) return 1L;
        return Long.parseLong(userDetails.getUsername());
    }
}
