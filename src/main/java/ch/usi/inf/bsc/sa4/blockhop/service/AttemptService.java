package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;

    public AttemptService(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    /// Creates a new in-progress attempt for a user on a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates and persists a new in-progress attempt for the given user and level
    /// @param userId  the id of the user starting the attempt
    /// @param level   the level being attempted
    /// @return the newly created and saved attempt
    /// @throws IllegalArgumentException if the level is not published
    ///
    public Attempt startAttempt(String userId, Level level) {
        validateAttempt(userId, level);
        Attempt attempt = new Attempt(userId, level.getId(), LocalDateTime.now());
        return attemptRepository.save(attempt);
    }

    /// Marks an attempt as completed and evaluates whether it satisfies the level's clear condition.
    ///
    /// @spec.requires nothing
    /// @spec.modifies the attempt with the given id
    /// @spec.effects sets the attempt as completed if the clear condition is met, persists it
    /// @param attemptId the id of the attempt to complete
    /// @param level     the level associated with the attempt
    /// @param endedAt   the time the attempt was completed
    /// @return the updated attempt
    /// @throws IllegalArgumentException if the attempt is not found,
    ///                                  or if the attempt does not belong to the given level
    ///
    public Attempt completeAttempt(String attemptId, Level level, LocalDateTime endedAt) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));

        if (!attempt.getLevelId().equals(level.getId())) {
            throw new IllegalArgumentException("Attempt does not belong to this level");
        }

        attempt.complete(endedAt);
        return attemptRepository.save(attempt);
    }

    /// Retrieves all attempts of a user on a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns all attempts by the given user on the given level
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    /// @return a list of attempts by the user on the level
    ///
    public List<Attempt> getAttemptsForUserAndLevel(String userId, String levelId) {
        return attemptRepository.findAllByUserIdAndLevelId(userId, levelId);
    }

    /// Verifies whether the creator has successfully completed the current version of the level
    /// from scratch, meaning there is at least one successful attempt that started after the
    /// level was last edited.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the creator has a successful attempt started after lastEditedAt
    /// @param level        the level to check
    /// @param lastEditedAt the time the level was last edited
    /// @return true if the creator has completed the current version of the level from scratch
    ///
    public boolean hasCreatorCompletedLevelFromScratch(Level level, LocalDateTime lastEditedAt) {
        List<Attempt> successfulAttempts = attemptRepository
                .findAllByUserIdAndLevelIdAndCompletedTrue(level.getCreatorSwitchId(), level.getId());

        return successfulAttempts.stream()
                .anyMatch(attempt -> attempt.getStartedAt().isAfter(lastEditedAt));
    }

    /// Determines whether an attempt is successful.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the attempt is completed and satisfies the level's clear condition
    /// @param attempt the attempt to evaluate
    /// @param level   the level the attempt belongs to
    /// @return true if the attempt is completed and matches the level's clear condition, false otherwise
    ///
    public boolean isSuccessful(Attempt attempt, Level level) {
        return attempt.isCompleted() && matchesClearCondition(attempt, level.getClearCondition());
    }

    /// Checks whether the attempt satisfies the given clear condition.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the attempt satisfies the clear condition
    /// @param attempt        the attempt to check
    /// @param clearCondition the clear condition to match against
    /// @return true if the attempt matches the clear condition, false otherwise
    ///
    public boolean matchesClearCondition(Attempt attempt, ClearCondition clearCondition) {
        ClearConditionType type = clearCondition.getType();

        return switch (type) {
            case NONE -> true;
            case COLLECT_COINS,
                 KILL_SNAILS,
                 KILL_SLIMES,
                 BREAK_BOXES,
                 KILL_ENEMIES -> attempt.isCompleted();
        };
    }

    /// Validates that a user can attempt the given level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the level is not published
    /// @param userId the id of the user
    /// @param level  the level to validate
    /// @throws IllegalArgumentException if the level is not published
    ///
    public void validateAttempt(String userId, Level level) {
        if (!level.isPublished()) {
            throw new IllegalArgumentException("Cannot attempt an unpublished level");
        }
    }
}