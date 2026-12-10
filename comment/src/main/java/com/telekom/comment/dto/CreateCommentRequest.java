package com.telekom.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCommentRequest {
    @NotNull(message = "Blog ID cannot be null")
    private Long blogId;

    @NotBlank(message = "Comment content cannot be empty")
    private String content;

    @NotNull(message = "User ID cannot be null")
    @Positive(message = "User ID must be a greater than 0")
    private Long userId;
}
