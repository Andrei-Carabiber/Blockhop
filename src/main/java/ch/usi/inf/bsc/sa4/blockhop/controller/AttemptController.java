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


package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.AttemptService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

import java.util.List;
import java.util.stream.Collectors;


/// REST controller for managing level attempts.
/// Endpoints to start, complete, and fetch user level attempts.
@RestController
public class AttemptController {

    /// Handles logic for starting and finishing level attempts
    private final AttemptService attemptService;

    /// Provides access to level metadata and requirements
    private final LevelService levelService;

    /// Manages user account information and persistence
    private final UserService userService;

    /// Constructs a new AttemptController with the required services.
    ///
    /// @param attemptService the service handling attempt-related business logic
    /// @param levelService   the service handling level-related business logic
    /// @param userService    the service handling user-related business logic
    @Autowired
    public AttemptController(final AttemptService attemptService,
                             final LevelService levelService,
                             final UserService userService) {
        this.attemptService = attemptService;
        this.levelService = levelService;
        this.userService = userService;
    }

    /// Helper method to map an Attempt domain model to an AttemptDto.
    /// The isSuccessful check is delegated to AttemptService to keep
    /// domain logic out of the controller.
    ///
    /// @param attempt the domain model to map
    /// @return the corresponding Data Transfer Object (DTO)
    ///
    private AttemptDto toDto(final Attempt attempt) {
        return toDto(attempt, true);
    }

    /// Helper method to map an Attempt domain model to an AttemptDto,
    /// with an explicit reachedEndGate flag.
    ///
    /// @param attempt        the domain model to map
    /// @param reachedEndGate whether the player reached the end gate
    /// @return the corresponding Data Transfer Object (DTO)
    ///
    private AttemptDto toDto(final Attempt attempt, final boolean reachedEndGate) {
        return AttemptDto.from(attempt, reachedEndGate && attemptService.isSuccessful(attempt));
    }

    /// Starts a new attempt for the specified level.
    ///
    /// @param levelId            the ID of the level to attempt
    /// @param authentication the OAuth2 authentication token
    /// @return a ResponseEntity containing the created AttemptDto
    ///         and an HTTP 201 Created status
    ///
    @PostMapping("/levels/{id}/attempts")
    public ResponseEntity<AttemptDto> startAttempt(
        @PathVariable("id") final String levelId,
        @RequestBody(required = false) final CreateAttemptDto dto,
        final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        final Level level = levelService.getLevelById(levelId);
        final Integer startedFromCheckpoint = dto != null ? dto.startedFromCheckpoint() : null;
        final Attempt attempt = attemptService.startAttempt(userId, level, startedFromCheckpoint);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(attempt));
    }

    /// Completes a specific attempt.
    ///
    /// @param levelId             the ID of the attempt to complete
    /// @param dto            the DTO containing the completion details
    /// @param authentication the OAuth2 authentication token
    /// @return a ResponseEntity containing the completed
    ///         AttemptDto and an HTTP 200 OK status
    ///
    @PostMapping("/attempts/{id}/complete")
    public ResponseEntity<AttemptDto> completeAttempt(
        @PathVariable("id") final String levelId,
        @RequestBody final CompleteAttemptDto dto,
        final OAuth2AuthenticationToken authentication) {

        final Level level = levelService.getLevelById(dto.levelId());
        final Attempt completedAttempt = attemptService.completeAttempt(levelId, level, dto);

        return ResponseEntity.ok(toDto(completedAttempt, dto.reachedEndGate()));
    }

    /// Retrieves the current user's attempts for the specified level.
    ///
    /// @param levelId             the ID of the level
    /// @param authentication the OAuth2 authentication token
    /// @return a ResponseEntity containing a list of AttemptDto
    ///         and an HTTP 200 OK status
    ///
    @GetMapping("/levels/{id}/attempts/me")
    public ResponseEntity<List<AttemptDto>> getAttemptsForUserAndLevel(
        @PathVariable("id") final String levelId,
        final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        final List<Attempt> attempts = attemptService.getAttemptsForUserAndLevel(userId, levelId);

        final List<AttemptDto> dto = attempts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dto);
    }

    /// Retrieves the current user's stats.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return a ResponseEntity containing a UserStatsDto and an HTTP 200 OK status
    ///
    @GetMapping("/stats/me")
    public ResponseEntity<UserStatsDto> getStatsForUser(
        final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.ok(userService.getUserStats(userId));
    }
}