package ch.usi.inf.bsc.sa4.blockhop.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;
import ch.usi.inf.bsc.sa4.blockhop.model.User;

///
/// @author Matteo Garzon
/// troubleshooting
///

@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface UserRepository extends MongoRepository<User, String> {
    
    /// Retrieves a user from the database using the Switch authentication ID
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects gets user associated with given id from database
    /// @param switchId the Switch authentication ID of the user
    /// @return an Optional containing the user if found, empty otherwise
    ///
    Optional<User> findById(String switchId);

}