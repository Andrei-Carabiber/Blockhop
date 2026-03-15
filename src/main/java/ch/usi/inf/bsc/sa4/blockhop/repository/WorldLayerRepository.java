package ch.usi.inf.bsc.sa4.blockhop.repository;

import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WorldLayerRepository extends MongoRepository<WorldLayer, String> {
}
