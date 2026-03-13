package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AttemptRepository extends MongoRepository<Attempt, String> {

    int countDistinctPlayersByLevelIdInPeriod(Level level);

    int countDistinctCompletedPlayersByLevelIdInPeriod(Level level);

}