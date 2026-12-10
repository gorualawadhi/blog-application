
package com.telekom.reaction.service;

import com.telekom.reaction.dto.CreateReactionRequest;
import com.telekom.reaction.dto.ReactionResponse;
import com.telekom.reaction.dto.UpdateReactionRequest;

import com.telekom.reaction.entity.Reaction;
import com.telekom.reaction.entity.TargetType;

import com.telekom.reaction.exception.ReactionNotFoundException;
import com.telekom.reaction.repository.ReactionRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final UserValidator userValidator;

    public ReactionService(
            ReactionRepository reactionRepository,
            UserValidator userValidator) {
        this.reactionRepository = reactionRepository;
        this.userValidator = userValidator;
    }

    public ReactionResponse createReaction(CreateReactionRequest request) {

        // Verify that the user exists in User Service.
        userValidator.validateUser(request.userId());

        // Find an existing reaction by the same user and target.
        return reactionRepository.findByUserIdAndTargetTypeAndTargetId(
                request.userId(),
                request.targetType(),
                request.targetId()
        ).map(existingReaction -> {

            // Update instead of inserting a duplicate.
            existingReaction.setReactionType(request.reactionType());

            return toResponse(reactionRepository.save(existingReaction));

        }).orElseGet(() -> {

            Reaction reaction = new Reaction();

            reaction.setUserId(request.userId());
            reaction.setTargetType(request.targetType());
            reaction.setTargetId(request.targetId());
            reaction.setReactionType(request.reactionType());

            try {
                return toResponse(reactionRepository.save(reaction));
            } catch (DataIntegrityViolationException ex) {
                throw ex;
            }
        });
    }

    @Transactional(readOnly = true)
    public List<ReactionResponse> getAllReactions() {

        return reactionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReactionResponse getReactionById(Long id) {

        Reaction reaction = getReactionEntity(id);

        return toResponse(reaction);
    }

    @Transactional(readOnly = true)
    public List<ReactionResponse> getReactionsByTarget(
            TargetType targetType,
            Long targetId) {

        return reactionRepository
                .findByTargetTypeAndTargetId(targetType, targetId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ReactionResponse updateReaction(
            Long id,
            UpdateReactionRequest request) {

        Reaction reaction = getReactionEntity(id);

        reaction.setReactionType(request.reactionType());

        return toResponse(reactionRepository.save(reaction));
    }

    public void deleteReaction(Long id) {

        Reaction reaction = getReactionEntity(id);

        reactionRepository.delete(reaction);
    }

    private Reaction getReactionEntity(Long id) {

        return reactionRepository.findById(id)
                .orElseThrow(() ->
                        new ReactionNotFoundException(
                                "Reaction not found with id: " + id
                        ));
    }

    private ReactionResponse toResponse(Reaction reaction) {

        return new ReactionResponse(
                reaction.getId(),
                reaction.getUserId(),
                reaction.getTargetType(),
                reaction.getTargetId(),
                reaction.getReactionType(),
                reaction.getCreatedAt(),
                reaction.getUpdatedAt()
        );
    }
}
