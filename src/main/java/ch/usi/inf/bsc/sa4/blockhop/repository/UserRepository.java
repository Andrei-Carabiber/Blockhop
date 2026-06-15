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