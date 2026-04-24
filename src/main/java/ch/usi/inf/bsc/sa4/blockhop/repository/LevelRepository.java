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
                    "} }",

            "{ $project: { " +
                    "    'title': 1, 'creatorSwitchId': 1, 'description': 1, 'worldLayer': 1, 'objectLayer': 1, 'clearCondition': 1, 'published': 1, 'thumbnailUrl': 1, 'thumbnailPublicId': 1, " +
                    "    'playerCount': { '$size': '$uniquePlayerIds' }, " +
                    "    'completedCount': { '$size': { '$setUnion': '$successfulAttempts.userId' } } " +
                    "} }",
            "{ $addFields: { " +
                    "    'ratio': { " +
                    "        $cond: [ { $eq: ['$playerCount', 0] }, 0.0, { $divide: ['$completedCount', '$playerCount'] } ] " +
                    "    } " +
                    "} }",

            "{ $sort: { 'ratio': -1 } }"
    })
    List<Level> getLevelsSortedByRatio();



}



