package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;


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

}



