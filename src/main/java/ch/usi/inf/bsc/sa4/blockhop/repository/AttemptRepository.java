package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;

public interface AttemptRepository extends MongoRepository<Attempt, String> {

    /// Counts the number of attempts for a specific level within a given time period.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts all attempts for the level in the given period
    /// @param levelId   the id of the level
    /// @param startedAt the start of the time period (inclusive)
    /// @param endedAt   the end of the time period (inclusive)
    /// @return the number of attempts for the level in the period
    ///
    @Query(value = "{ 'levelId': ?0, 'startedAt': { $gte: ?1, $lte: ?2 } }", count = true)
    long countAttemptsByLevelInPeriod(String levelId,
                                      LocalDateTime startedAt,
                                      LocalDateTime endedAt);

    /// Counts the number of completed attempts for a specific level within a given time period.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts all completed attempts for the level in the given period
    /// @param levelId   the id of the level
    /// @param startedAt the start of the time period (inclusive)
    /// @param endedAt   the end of the time period (inclusive)
    /// @return the number of completed attempts for the level in the period
    ///
    @Query(value = "{ 'levelId': ?0, 'completed': true, 'startedAt': { $gte: ?1, $lte: ?2 } }", count = true)
    long countCompletedAttemptsByLevelInPeriod(String levelId,
                                               LocalDateTime startedAt,
                                               LocalDateTime endedAt);
}