package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import org.springframework.stereotype.Service;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;

    public AttemptService(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    /// Determines whether an attempt is successful.
    /// The attempt must already be validated before calling this method.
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

    /// Validates that an attempt is consistent with the given level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the attempt is not valid for the given level
    /// @param attempt the attempt to validate
    /// @param level   the level the attempt belongs to
    /// @throws IllegalArgumentException if the level is not published,
    ///                                  or if the attempt's levelId does not match the level's id
    ///
    public void validateAttempt(Attempt attempt, Level level) {
        if (!level.isPublished()) {
            throw new IllegalArgumentException("Cannot attempt an unpublished level");
        }
        if (!attempt.getLevelId().toString().equals(level.getId())) {
            throw new IllegalArgumentException("Attempt levelId does not match level id");
        }
    }
}