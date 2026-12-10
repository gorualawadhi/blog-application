
package com.telekom.reaction.controller;

import com.telekom.reaction.dto.CreateReactionRequest;
import com.telekom.reaction.dto.ReactionResponse;
import com.telekom.reaction.dto.UpdateReactionRequest;

import com.telekom.reaction.entity.TargetType;
import com.telekom.reaction.service.ReactionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reactions")
public class ReactionController {

    private final ReactionService reactionService;

    public ReactionController(ReactionService reactionService) {
        this.reactionService = reactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReactionResponse createReaction(
            @Valid @RequestBody CreateReactionRequest request) {

        return reactionService.createReaction(request);
    }

    @GetMapping
    public List<ReactionResponse> getAllReactions() {
        return reactionService.getAllReactions();
    }

    @GetMapping("/{id}")
    public ReactionResponse getReactionById(
            @PathVariable Long id) {

        return reactionService.getReactionById(id);
    }

    @GetMapping("/target/{targetType}/{targetId}")
    public List<ReactionResponse> getReactionsByTarget(
            @PathVariable TargetType targetType,
            @PathVariable Long targetId) {

        return reactionService.getReactionsByTarget(
                targetType,
                targetId
        );
    }

    @PutMapping("/{id}")
    public ReactionResponse updateReaction(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReactionRequest request) {

        return reactionService.updateReaction(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReaction(@PathVariable Long id) {

        reactionService.deleteReaction(id);
    }
}
