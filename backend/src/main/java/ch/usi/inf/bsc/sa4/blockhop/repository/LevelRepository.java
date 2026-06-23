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

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

///
/// @author Shasvitha
/// troubleshooting
///
public interface LevelRepository extends MongoRepository<Level, String> {

    /// Closing braces for aggregation stages that end with two nested objects.
    String END_STAGE = "} }";

    /// Get a level by id
    ///
    /// @param id the level id
    /// @return an Optional that contains the Level if exists or empty if not
    Optional<Level> findById(String id);

    /// Save a level in the database
    ///
    /// @param level the level you want to save
    /// @return The level that was saved
    Level save(Level level);

    /// Get all published levels
    ///
    /// @return A list of all published levels
    List<Level> findAllByPublishedTrue();

    /// Get all published levels by someone
    ///
    /// @param creatorSwitchId the level's creator ID
    /// @return A list of all published levels by the creator
    List<Level> findAllByCreatorSwitchId(String creatorSwitchId);

    /// Get all published levels sorted by attempts number (popularity)
    ///
    /// @return a list of all levels sorted by popularity
    @Aggregation(pipeline = {
            "{ $match: { 'published': true } }",
            "{ $lookup: { from: 'attempts', localField: '_id', foreignField: 'levelId', as: 'attempts' } }",
            "{ $addFields: { attemptCount: { $size: { $setUnion: '$attempts.userId' } } } }",
            "{ $sort: { attemptCount: -1 } }"
    })
    List<Level> getLevelsSortedByAttempts();

    /// Get all levels sorted by ratio
    ///
    /// @return a list of all levels sorted by ratio
    @Aggregation(pipeline = {
            "{ $match: { 'published': true } }",

            "{ $lookup: { from: 'attempts', localField: '_id', foreignField: 'levelId', as: 'allAttempts' } }",

            "{ $project: { " +
                    "    'title': 1, 'creatorSwitchId': 1, 'description': 1, 'worldLayer': 1, 'objectLayer': 1, 'clearCondition': 1, 'published': 1, 'thumbnailUrl': 1, 'thumbnailPublicId': 1, " +
                    "    'uniquePlayerIds': { '$setUnion': '$allAttempts.userId' }, " +
                    "    'successfulAttempts': { " +
                    "        '$filter': { " +
                    "            input: '$allAttempts', as: 'a', cond: { '$eq': ['$$a.completed', true] } " +
                    "        } " +
                    "    } " +
                    END_STAGE,

            "{ $project: { " +
                    "    'title': 1, 'creatorSwitchId': 1, 'description': 1, 'worldLayer': 1, 'objectLayer': 1, 'clearCondition': 1, 'published': 1, 'thumbnailUrl': 1, 'thumbnailPublicId': 1, " +
                    "    'playerCount': { '$size': '$uniquePlayerIds' }, " +
                    "    'completedCount': { '$size': { '$setUnion': '$successfulAttempts.userId' } } " +
                    END_STAGE,
            "{ $addFields: { " +
                    "    'ratio': { " +
                    "        $cond: [ { $eq: ['$playerCount', 0] }, 0.0, { $divide: ['$completedCount', '$playerCount'] } ] " +
                    "    } " +
                    END_STAGE,

            "{ $sort: { 'ratio': -1 } }"
    })
    List<Level> getLevelsSortedByRatio();


    /// Get all levels filtered by criteria
    /// @param minClearRate   the minimum of the ratio of completions to attempts
    /// @param maxClearRate   the maximum of the ratio of completions to attempts
    /// @param minAttempts    the minimum attempts
    /// @param maxAttempts    the maximum attempts
    /// @param query          the free-text query for the title or description
    /// @param maxResults     the maximum number of results
    /// @return a list of all levels filtered by the criteria
    @Aggregation(pipeline = {
            "{ $match: { 'published': true } }",
            //to compute stats
            "{ $lookup: { " +
                    "from: 'attempts', " +
                    "let: { levelId: '$_id', publishedAt: '$lastPublishedAt' }, " +
                    "pipeline: [{ $match: { $expr: { $and: [ " +
                    "{ $eq: ['$levelId', { $toString: '$$levelId' }] }, " +
                    "{ $gte: ['$startedAt', '$$publishedAt'] } " +
                    "] } } }], " +
                    "as: 'allAttempts' " +
                    END_STAGE,
            //compute player count and completed count
            "{ $addFields: { " +
                    "'uniquePlayerIds': { '$setUnion': '$allAttempts.userId' }, " +
                    "'completedIds': { '$setUnion': { '$map': { " +
                    "    input: { '$filter': { input: '$allAttempts', as: 'a', cond: { '$eq': ['$$a.completed', true] } } }, " +
                    "    as: 'a', in: '$$a.userId' } } } " +
                    END_STAGE,
            //get clearRate
            "{ $addFields: { " +
                    "'playerCount': { '$size': '$uniquePlayerIds' }, " +
                    "'completedCount': { '$size': '$completedIds' }, " +
                    "'totalAttempts': { '$size': '$allAttempts' }, " +
                    "'clearRate': { '$cond': [ { '$eq': [{ '$size': '$uniquePlayerIds' }, 0] }, 0.0, " +
                    "    { '$divide': [{ '$size': '$completedIds' }, { '$size': '$uniquePlayerIds' }] } ] } " +
                    END_STAGE,
            //match search criteria
            "{ $match: { " +
                    "'clearRate': { '$gte': ?0, '$lte': ?1 }, " +
                    "'playerCount': { '$gte': ?2, '$lte': ?3 }, " +
                    "'$or': [ " +
                    "    { 'title': { '$regex': ?4, '$options': 'i' } }, " +
                    "    { 'description': { '$regex': ?4, '$options': 'i' } } " +
                    "] " +
                    END_STAGE,
            "{ $limit: ?5 }"
    })
    List<Level> getLevelsBySearchCriteria(
            double minClearRate,
            double maxClearRate,
            long minAttempts,
            long maxAttempts,
            String query,
            int maxResults
    );





}