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

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

///
/// @author Thamid
/// Troubleshooting
///
public interface AttemptRepository extends MongoRepository<Attempt, String> {

    /// Aggregation stage that counts resulting documents into field "total".
    String COUNT_TOTAL = "{ '$count': 'total' }";
    /// Aggregation stage that groups results by userId.
    String GROUP_USER = "{ '$group': { '_id': '$userId' } }";
    /// Aggregation stage that groups results by levelId.
    String GROUP_LEVEL = "{ '$group': { '_id': '$levelId' } }";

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

    /// Counts the number of completed attempts
    /// for a specific level within a given time period.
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

    /// Counts the number of distinct users who
    /// attempted a specific level within a given time period.
    ///
    /// @param levelId   the id of the level
    /// @param startedAt the start of the time period (inclusive)
    /// @param endedAt   the end of the time period (inclusive)
    /// @return the number of distinct users who attempted the level in the period
    ///
    @Aggregation(pipeline = {
        "{ '$match': { 'levelId': ?0, 'startedAt': { '$gte': ?1, '$lte': ?2 } } }",
        GROUP_USER,
        COUNT_TOTAL
    })
    Integer countDistinctPlayersByLevelInPeriod(String levelId,
                                                LocalDateTime startedAt,
                                                LocalDateTime endedAt);

    /// Counts the number of distinct users
    /// who completed a specific level within a given time period.
    ///
    /// @param levelId   the id of the level
    /// @param startedAt the start of the time period (inclusive)
    /// @param endedAt   the end of the time period (inclusive)
    /// @return the number of distinct users who completed the level in the period
    ///
    @Aggregation(pipeline = {
        "{ '$match': { 'levelId': ?0, 'completed': true, 'startedAt': { '$gte': ?1, '$lte': ?2 } } }",
        GROUP_USER,
        COUNT_TOTAL
    })
    Integer countDistinctPlayersCompletedByLevelInPeriod(String levelId,
                                                         LocalDateTime startedAt,
                                                         LocalDateTime endedAt);

    /// Retrieves all attempts of a specific user for a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns all attempts matching the given userId and levelId
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    /// @return a list of attempts by the user on the level
    ///
    List<Attempt> findAllByUserIdAndLevelId(String userId, String levelId);

    /// Deletes all attempts of a specific user for a specific level.
    /// Used when the level creator modifies their level to invalidate old attempts.
    ///
    /// @spec.requires nothing
    /// @spec.modifies the attempt repository
    /// @spec.effects deletes all attempts by the given userId and levelId
    /// @param userId  the id of the user whose attempts should be deleted
    /// @param levelId the id of the level whose attempts should be deleted
    ///
    void deleteByUserIdAndLevelId(String userId, String levelId);

    /// Retrieves the most recent attempt of a specific user for a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns most recent attempt with given userId and levelId
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    /// @return an Optional containing the most recent attempt, or empty if none exists
    ///
    Optional<Attempt> findTopByUserIdAndLevelIdOrderByStartedAtDesc(String userId, String levelId);

    /// Retrieves the successful attempts of a specific user for a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns completed attempts with given userId and levelId
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    /// @return a list of completed attempts by the user on the level
    ///
    List<Attempt> findAllByUserIdAndLevelIdAndCompletedTrue(String userId, String levelId);


    /// Counts the number of distinct levels played by a specific user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts distinct levelIds for attempts with given userId
    /// @param userId the id of the user
    /// @return an Optional containing the number of distinct levels played by the user,
    ///         or empty if the user has no attempts
    ///
    @Aggregation(pipeline = {
        "{ '$match': { 'userId': ?0 } }",
        GROUP_LEVEL,
        COUNT_TOTAL
    })
    Optional<Integer> countDistinctLevelsByUserId(String userId);

    /// Counts the number of distinct levels completed by a specific user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts distinct levelIds for completed attempts with given userId
    /// @param userId the id of the user
    /// @return an Optional with the number of distinct levels completed by the user,
    ///         or empty if the user has no completed attempts
    ///
    @Aggregation(pipeline = {
        "{ '$match': { 'userId': ?0, 'completed': true } }",
        GROUP_LEVEL,
        COUNT_TOTAL
    })
    Optional<Integer> countDistinctLevelsByUserIdAndCompletedTrue(String userId);

    /// Counts the number of distinct published levels played by a specific user.
    /// Only levels whose IDs appear in the provided list are counted.
    ///
    /// @param userId     the id of the user
    /// @param levelIds   the list of published level IDs to restrict the count to
    /// @return an Optional containing the count, or empty if none
    ///
    @Aggregation(pipeline = {
        "{ '$match': { 'userId': ?0, 'levelId': { '$in': ?1 } } }",
        GROUP_LEVEL,
        COUNT_TOTAL
    })
    Optional<Integer> countDistinctLevelsByUserIdAndLevelIdIn(String userId, List<String> levelIds);

    /// Counts the number of distinct published levels completed by a specific user.
    /// Only levels whose IDs appear in the provided list are counted.
    ///
    /// @param userId     the id of the user
    /// @param levelIds   the list of published level IDs to restrict the count to
    /// @return an Optional containing the count, or empty if none
    ///
    @Aggregation(pipeline = {
        "{ '$match': { 'userId': ?0, 'completed': true, 'levelId': { '$in': ?1 } } }",
        GROUP_LEVEL,
        COUNT_TOTAL
    })
    Optional<Integer> countDistinctLevelsByUserIdAndCompletedTrueAndLevelIdIn(String userId, List<String> levelIds);
}