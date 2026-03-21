package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.AttemptService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
public class AttemptController {

    private final AttemptService attemptService;
    private final LevelService levelService;

    @Autowired
    public AttemptController(AttemptService attemptService, LevelService levelService) {
        this.attemptService = attemptService;
        this.levelService = levelService;
    }

    /// Helper method to map an Attempt domain model to an AttemptDto.
    ///
    /// @spec.effects returns a new AttemptDto mapped from the provided Attempt
    /// @param attempt the Attempt object
    /// @return the mapped AttemptDto
    ///
    private AttemptDto toDto(Attempt attempt) {
        return new AttemptDto(
                Optional.ofNullable(attempt.getId()), // Safely wraps the potentially null ID
                attempt.getUserId(),
                attempt.getLevelId(),
                attempt.isCompleted(),
                attempt.getStartedAt(),
                attempt.getEndedAt()
        );
    }

    /// Starts a new attempt for the specified level.
    ///
    /// @spec.effects returns a 201 Created response with the new AttemptDto if successful,
    ///               or a 400 Bad Request if the level is not found or not published
    /// @param id     the ID of the level to attempt
    /// @param userId the ID of the user starting the attempt
    /// @return ResponseEntity containing the AttemptDto and appropriate HTTP status
    ///
    @PostMapping("/levels/{id}/attempts")
    public ResponseEntity<AttemptDto> startAttempt(
            @PathVariable("id") String id,
            @RequestParam String userId) {
        try {
            Level level = levelService.getLevelById(id);
            Attempt attempt = attemptService.startAttempt(userId, level);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(attempt));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /// Completes a specific attempt.
    ///
    /// @spec.effects returns a 200 OK response with the updated AttemptDto if successful,
    ///               or a 400 Bad Request if the attempt or level is not found, or validation fails
    /// @param id  the ID of the attempt to complete
    /// @param dto the CompleteAttemptDto containing the levelId and endedAt time
    /// @return ResponseEntity containing the updated AttemptDto and appropriate HTTP status
    ///
    @PostMapping("/attempts/{id}/complete")
    public ResponseEntity<AttemptDto> completeAttempt(
            @PathVariable("id") String id,
            @RequestBody CompleteAttemptDto dto) {
        try {
            Level level = levelService.getLevelById(dto.levelId());
            Attempt completedAttempt = attemptService.completeAttempt(id, level, dto.endedAt());
            return ResponseEntity.ok(toDto(completedAttempt));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /// Returns the current user's attempts for the specified level.
    ///
    /// @spec.effects returns a 200 OK response with a list of AttemptDto objects for the user and level
    /// @param id     the ID of the level
    /// @param userId the ID of the current user
    /// @return ResponseEntity containing the list of AttemptDtos
    ///
    @GetMapping("/levels/{id}/attempts/me")
    public ResponseEntity<List<AttemptDto>> getAttemptsForUserAndLevel(
            @PathVariable("id") String id,
            @RequestParam String userId) {
        try {
            List<Attempt> attempts = attemptService.getAttemptsForUserAndLevel(userId, id);
            List<AttemptDto> dtos = attempts.stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}