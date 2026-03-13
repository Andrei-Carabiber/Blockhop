package ch.usi.inf.bsc.sa4.blockhop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;


/*

 */


public interface LevelRepository extends MongoRepository<Level, String> {

    Optional<Level> findById(String id);

    Level save(Level level);

    List<Level> findAllByPublishedTrue();

    List<Level> findAllByCreatorSwitchId(String creatorSwitchId);

}



