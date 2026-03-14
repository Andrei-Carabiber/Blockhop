package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;

public interface AttemptRepository extends MongoRepository<Attempt, String> {

    /// Counts the number of distinct players who attempted a specific level
    /// within a given time period.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts players who attempted the level in the given period
    /// @param levelId   the id of the level
    /// @param startedAt the start of the time period (inclusive)
    /// @param endedAt   the end of the time period (inclusive)
    /// @return the number of distinct players who attempted the level in the period
    ///
    @Query(value = "{ 'levelId': ?0, 'startedAt': { $gte: ?1, $lte: ?2 } }", count = true)
    long countDistinctPlayersByLevelIdInPeriod(Long levelId,
                                               LocalDateTime startedAt,
                                               LocalDateTime endedAt);

    /// Counts the number of distinct players who successfully completed a specific
    /// level within a given time period.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts players who completed the level in the given period
    /// @param levelId   the id of the level
    /// @param startedAt the start of the time period (inclusive)
    /// @param endedAt   the end of the time period (inclusive)
    /// @return the number of distinct players who completed the level in the period
    ///
    @Query(value = "{ 'levelId': ?0, 'completed': true, 'startedAt': { $gte: ?1, $lte: ?2 } }", count = true)
    long countDistinctCompletedPlayersByLevelIdInPeriod(Long levelId,
                                                        LocalDateTime startedAt,
                                                        LocalDateTime endedAt);
}