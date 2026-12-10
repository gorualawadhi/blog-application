package com.telekom.reaction.dto;

import com.telekom.reaction.entity.ReactionType;
import com.telekom.reaction.entity.TargetType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateReactionRequest(

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be greater than 0")
    Long userId,

    @NotNull(message = "Target type is required")
    TargetType targetType,

    @NotNull(message = "Target ID is required")
    @Positive(message = "Target ID must be greater than 0")
    Long targetId,

    @NotNull(message = "Reaction type is required")
    ReactionType reactionType

) {}
