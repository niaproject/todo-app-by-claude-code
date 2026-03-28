package com.example.app.dto.request;

import com.example.app.entity.TodoCategory;
import com.example.app.entity.TodoPriority;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class TodoRequest {

    @NotBlank
    private String title;

    private String description;

    private TodoCategory category = TodoCategory.OTHER;

    private TodoPriority priority = TodoPriority.MEDIUM;

    private LocalDate dueDate;

    private Set<String> tagNames;
}
