package com.telekom.comment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.telekom.comment.dto.CreateCommentRequest;
import com.telekom.comment.dto.UpdateCommentRequest;
import com.telekom.comment.entity.Comment;
import com.telekom.comment.service.CommentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // Create comment
    @PostMapping
    public ResponseEntity<Comment> createComment(
            @Valid @RequestBody CreateCommentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.createComment(request));
    }

    // Get all comments
    @GetMapping
    public ResponseEntity<List<Comment>> getAllComments() {

        return ResponseEntity.ok(commentService.getAllComments());
    }

    // Get comment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Comment> getCommentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(commentService.getCommentById(id));
    }

    // Get comments by Blog ID
    @GetMapping("/blog/{blogId}")
    public ResponseEntity<List<Comment>> getCommentsByBlogId(
            @PathVariable Long blogId) {

        return ResponseEntity.ok(
                commentService.getCommentsByBlogId(blogId));
    }

    // Update comment
    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCommentRequest request) {

        return ResponseEntity.ok(
                commentService.updateComment(id, request));
    }

    // Delete comment
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long id) {

        commentService.deleteComment(id);

        return ResponseEntity.noContent().build();
    }
}
