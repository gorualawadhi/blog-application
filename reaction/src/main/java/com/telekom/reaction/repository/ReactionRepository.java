
package com.telekom.reaction.repository;

import com.telekom.reaction.entity.Reaction;
import com.telekom.reaction.entity.TargetType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReactionRepository extends JpaRepository<Reaction, Long> {

    Optional<Reaction> findByUserIdAndTargetTypeAndTargetId(
            Long userId,
            TargetType targetType,
            Long targetId
    );

    List<Reaction> findByTargetTypeAndTargetId(
            TargetType targetType,
            Long targetId
    );

    boolean existsByUserIdAndTargetTypeAndTargetId(
            Long userId,
            TargetType targetType,
            Long targetId
    );
}
