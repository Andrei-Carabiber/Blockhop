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