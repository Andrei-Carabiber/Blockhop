/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/// 
/// Repository to perform operations 
/// on the 'reactions' document
/// 
public interface LevelReactionRepository extends MongoRepository<LevelReaction, String> {

    /// Counts the number of users who liked a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts all reactions with given levelId and type LIKE
    /// @param levelId the id of the level
    /// @return the number of users who liked the level
    ///
    int countByLevelIdAndType(String levelId, ReactionType type);

    /// Retrieves all reactions of a specific type made by a specific user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns all reactions matching the given userId and type
    /// @param userId the id of the user
    /// @param type   the type of reaction
    /// @return a list of reactions by the user of the given type
    ///
    List<LevelReaction> findAllByUserIdAndType(String userId, ReactionType type);

    /// Retrieves a specific reaction by user, level, and type.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the reaction for a given levelId 
    ///               matching the given userId and type
    /// @param userId the id of the user
    /// @param levelId the id of the user
    /// @param type   the type of reaction
    /// @return a list of reactions by the user of the given type
    ///
    Optional<LevelReaction> findByUserIdAndLevelIdAndType(String userId, String levelId, ReactionType type);


    /// Retrieves all reactions for a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns all reactions matching the given levelId
    /// @param levelId the id of the level
    /// @return a list of all reactions for the level
    ///
    List<LevelReaction> findAllByLevelId(String levelId);
}