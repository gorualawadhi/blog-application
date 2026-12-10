package com.telekom.reaction.dto;

import com.telekom.reaction.entity.ReactionType;
import com.telekom.reaction.entity.TargetType;
import java.time.LocalDateTime;

public record ReactionResponse(
    Long id,
    Long userId,
    TargetType targetType,
    Long targetId,
    ReactionType reactionType,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}