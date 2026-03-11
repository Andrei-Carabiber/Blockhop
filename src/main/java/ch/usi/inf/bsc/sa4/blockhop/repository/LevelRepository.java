package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;


/*

 */


public interface LevelRepository extends MongoRepository<Level, Long> {

    Optional<Level> findById(Long id);

    Level save(Level level);

    List<Level> findAllByPublishedTrue();

    List<Level> findAllByCreatorSwitchId(String creatorSwitchId);

}


