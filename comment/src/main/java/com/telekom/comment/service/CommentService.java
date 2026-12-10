package com.telekom.comment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.telekom.comment.dto.CreateCommentRequest;
import com.telekom.comment.dto.UpdateCommentRequest;
import com.telekom.comment.entity.Comment;
import com.telekom.comment.exception.CommentNotFoundException;
import com.telekom.comment.repository.CommentRepository;

@Service
public class CommentService {
    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public Comment createComment(CreateCommentRequest request) {

        Comment comment = new Comment();
        comment.setUserId(request.getUserId());
        comment.setBlogId(request.getBlogId());
        comment.setContent(request.getContent());

        return commentRepository.save(comment);
    }

    // Get all comments
    public List<Comment> getAllComments() {
        return commentRepository.findAll();
    }

    // Get comment by ID
    public Comment getCommentById(Long id) {

        return commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));
    }

    // Get comments by Blog ID
    public List<Comment> getCommentsByBlogId(Long blogId) {
        return commentRepository.findByBlogId(blogId);
    }

    // Update comment
    public Comment updateComment(Long id, UpdateCommentRequest request) {

        Comment comment = getCommentById(id);

        comment.setUserId(request.getUserId());
        comment.setContent(request.getContent());

        return commentRepository.save(comment);
    }

    // Delete comment
    public void deleteComment(Long id) {

        Comment comment = getCommentById(id);

        commentRepository.delete(comment);
    }
}
