package com.telekom.reaction.dto;

import com.telekom.reaction.entity.ReactionType;
import jakarta.validation.constraints.NotNull;

public record UpdateReactionRequest(

    @NotNull(message = "Reaction type is required")
    ReactionType reactionType

) {}