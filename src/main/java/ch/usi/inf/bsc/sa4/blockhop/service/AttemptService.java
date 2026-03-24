package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final LevelRepository levelRepository;

    public AttemptService(AttemptRepository attemptRepository, LevelRepository levelRepository) {
        this.attemptRepository = attemptRepository;
        this.levelRepository = levelRepository;
    }

    /// Creates a new in-progress attempt for a user on a specific level.
    /// The level must be published, unless the user is the creator of the level,
    /// in which case they may attempt their own unpublished level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates and persists a new in-progress attempt for the given user and level
    /// @param userId the id of the user starting the attempt
    /// @param level  the level being attempted
    /// @return the newly created and saved attempt
    /// @throws IllegalArgumentException if the level is not published and the user is not the creator
    ///
    public Attempt startAttempt(String userId, Level level) {
        if (!level.isPublished() && !userId.equals(level.getCreatorSwitchId())) {
            throw new IllegalArgumentException("Cannot attempt an unpublished level");
        }
        Attempt attempt = new Attempt(userId, level.getId(), LocalDateTime.now());
        return attemptRepository.save(attempt);
    }

    /// Marks an attempt as completed and evaluates whether it satisfies the level's clear condition.
    /// If the creator successfully completes their own level, the level's needsRecompletionBeforePublish
    /// flag is set to false and the level is persisted.
    ///
    /// @spec.requires nothing
    /// @spec.modifies the attempt with the given id, and possibly the level's recompletion flag
    /// @spec.effects sets the attempt as completed, persists it, and updates and persists the level's
    ///               needsRecompletionBeforePublish flag if the creator completed it successfully
    /// @param attemptId the id of the attempt to complete
    /// @param level     the level associated with the attempt
    /// @param endedAt   the time the attempt was completed
    /// @return the updated attempt
    /// @throws NoSuchElementException   if the attempt is not found
    /// @throws IllegalArgumentException if the attempt does not belong to the given level
    ///
    public Attempt completeAttempt(String attemptId, Level level, LocalDateTime endedAt) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Attempt not found"));

        if (!attempt.getLevelId().equals(level.getId())) {
            throw new IllegalArgumentException("Attempt does not belong to this level");
        }

        attempt.complete(endedAt);

        if (attempt.getUserId().equals(level.getCreatorSwitchId()) && isSuccessful(attempt, level)) {
            level.setNeedsRecompletionBeforePublish(false);
            levelRepository.save(level);
        }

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

    /// Verifies whether the creator has successfully completed the current version
    /// of the level from scratch. This is determined by whether the level's
    /// needsRecompletionBeforePublish flag is false.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the creator has completed the current version of the level
    /// @param level the level to check
    /// @return true if the creator has completed the current version from scratch, false otherwise
    ///
    public boolean hasCreatorCompletedLevelFromScratch(Level level) {
        return !level.needsRecompletionBeforePublish();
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
        int targetValue = clearCondition.getValue();
    
        return switch (type) {
            case NONE -> true;
            case COLLECT_COINS -> attempt.getCoinsCollected() >= targetValue;
            case BREAK_BOXES -> attempt.getBoxesBroken() >= targetValue;
            case KILL_SNAILS -> attempt.getSnailsKilled() >= targetValue;
            case KILL_SLIMES -> attempt.getSlimesKilled() >= targetValue;
            case KILL_ENEMIES -> attempt.getSnailsKilled() + attempt.getSlimesKilled() >= targetValue;
        };
    }

    /// Validates that a user can attempt the given level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the user cannot attempt the level
    /// @param userId the id of the user
    /// @param level  the level to validate
    /// @throws IllegalArgumentException if the level is not published and the user is not the creator
    ///
    public void validateAttempt(String userId, Level level) {
        if (!level.isPublished() && !userId.equals(level.getCreatorSwitchId())) {
            throw new IllegalArgumentException("Cannot attempt an unpublished level");
        }
    }

    /// Updates the progress counters of an in-progress attempt.
    ///
    /// @spec.requires nothing
    /// @spec.modifies the attempt identified by attemptId
    /// @spec.effects increments the requested progress counter by the given amount and persists the updated attempt
    /// @param attemptId     the id of the attempt to update
    /// @param progressType  the type of progress to update
    /// @param amount        the amount to add
    /// @return the updated attempt
    /// @throws NoSuchElementException   if the attempt is not found
    /// @throws IllegalStateException    if the attempt is already completed
    /// @throws IllegalArgumentException if progressType is invalid or amount is negative
    public Attempt updateAttemptProgress(String attemptId, String progressType, int amount) {
        Attempt attempt = attemptRepository.findById(attemptId)
            .orElseThrow(() -> new NoSuchElementException("Attempt not found"));
            
        if (attempt.isCompleted()) {
            throw new IllegalStateException("Cannot update progress of a completed attempt");
        }
        
        String normalizedType = progressType.trim().toUpperCase();

        switch (normalizedType) {
            case "COINS" -> attempt.addCollectedCoins(amount);
            case "SNAILS" -> attempt.addKilledSnails(amount);
            case "SLIMES" -> attempt.addKilledSlimes(amount);
            case "BOXES" -> attempt.addBrokenBoxes(amount);
            default -> throw new IllegalArgumentException("Invalid progress type");
        }
        
        return attemptRepository.save(attempt);
    }
}