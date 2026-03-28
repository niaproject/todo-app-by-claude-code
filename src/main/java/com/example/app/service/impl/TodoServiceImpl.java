package com.example.app.service.impl;

import com.example.app.dto.request.TodoRequest;
import com.example.app.dto.response.PageResponse;
import com.example.app.dto.response.TodoResponse;
import com.example.app.entity.Tag;
import com.example.app.entity.Todo;
import com.example.app.entity.TodoCategory;
import com.example.app.entity.TodoPriority;
import com.example.app.entity.User;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.repository.TagRepository;
import com.example.app.repository.TodoRepository;
import com.example.app.repository.UserRepository;
import com.example.app.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TodoResponse> findAll(Long userId, TodoCategory category, TodoPriority priority,
                                               Boolean completed, Long tagId, Pageable pageable) {
        Page<TodoResponse> page = todoRepository
            .findByFilter(userId, category, priority, completed, tagId, pageable)
            .map(TodoResponse::new);
        return new PageResponse<>(page);
    }

    @Override
    @Transactional(readOnly = true)
    public TodoResponse findById(Long userId, Long todoId) {
        return new TodoResponse(getTodoForUser(userId, todoId));
    }

    @Override
    @Transactional
    public TodoResponse create(Long userId, TodoRequest request) {
        User user = userRepository.getReferenceById(userId);
        Todo todo = new Todo();
        todo.setUser(user);
        applyRequest(todo, request, userId);
        return new TodoResponse(todoRepository.save(todo));
    }

    @Override
    @Transactional
    public TodoResponse update(Long userId, Long todoId, TodoRequest request) {
        Todo todo = getTodoForUser(userId, todoId);
        applyRequest(todo, request, userId);
        return new TodoResponse(todoRepository.save(todo));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long todoId) {
        Todo todo = getTodoForUser(userId, todoId);
        todoRepository.delete(todo);
    }

    @Override
    @Transactional
    public TodoResponse toggleComplete(Long userId, Long todoId) {
        Todo todo = getTodoForUser(userId, todoId);
        todo.setCompleted(!todo.isCompleted());
        return new TodoResponse(todoRepository.save(todo));
    }

    private void applyRequest(Todo todo, TodoRequest request, Long userId) {
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCategory(request.getCategory() != null ? request.getCategory() : TodoCategory.OTHER);
        todo.setPriority(request.getPriority() != null ? request.getPriority() : TodoPriority.MEDIUM);
        todo.setDueDate(request.getDueDate());
        todo.setTags(resolveTags(request.getTagNames(), userId));
    }

    private Set<Tag> resolveTags(Set<String> tagNames, Long userId) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new HashSet<>();
        }
        Set<Tag> tags = new HashSet<>();
        User user = userRepository.getReferenceById(userId);
        for (String name : tagNames) {
            Tag tag = tagRepository.findByUserIdAndName(userId, name).orElseGet(() -> {
                Tag newTag = new Tag();
                newTag.setUser(user);
                newTag.setName(name);
                return tagRepository.save(newTag);
            });
            tags.add(tag);
        }
        return tags;
    }

    private Todo getTodoForUser(Long userId, Long todoId) {
        Todo todo = todoRepository.findById(todoId)
            .orElseThrow(() -> new ResourceNotFoundException("Todo", todoId));
        if (!todo.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Todo", todoId);
        }
        return todo;
    }
}
