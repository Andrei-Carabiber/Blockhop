package ch.usi.inf.bsc.sa4.blockhop.controller;



import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/// Mapper responsible for converting Level entities and related models into DTOs.
/// Centralizes all transformation logic to reduce coupling in LevelController.
@Component
public final class LevelMapper {

    /// Service for retrieving level statistics.
    @SuppressWarnings("java:S2384")
    private final LevelService levelService;

    /// Repository for resolving creator display names.
    @SuppressWarnings("java:S2384")
    private final UserRepository userRepository;

    /// Constructs a new LevelMapper with required dependencies.
    ///
    /// @param levelService    the service used for level statistics
    /// @param userRepository  the repository used for user lookups
    private LevelMapper(final LevelService levelService, final UserRepository userRepository) {
        this.levelService = levelService;
        this.userRepository = userRepository;
    }

    /// Resolves a human-readable display name from a creator's switchId.
    /// Returns the portion of the username before '@' if it is an email address,
    /// otherwise returns the full username.
    /// Falls back to the raw switchId if not found.
    ///
    /// @param creatorSwitchId the OAuth subject ID of the creator
    /// @return a display-friendly name
    public String resolveCreatorName(final String creatorSwitchId) {
        return userRepository.findById(creatorSwitchId)
                .map(user -> {
                    final String username = user.getUsername();
                    if (username != null && username.contains("@")) {
                        return username.substring(0, username.indexOf('@'));
                    }
                    return username != null ? username : creatorSwitchId;
                })
                .orElse(creatorSwitchId);
    }

    /// Converts a ClearCondition model into its DTO representation.
    ///
    /// @param clearCondition the model to transform
    /// @return the resulting DTO
    /// @throws IllegalArgumentException if the clearCondition or its type is null
    public ClearConditionDto toClearConditionDto(final ClearCondition clearCondition) {
        if (clearCondition == null || clearCondition.getType() == null) {
            throw new IllegalArgumentException("ClearCondition cannot be null");
        }
        return new ClearConditionDto(
                clearCondition.getType().toString(),
                clearCondition.getValue());
    }

    /// Converts a Level entity into a detailed DTO including statistics.
    ///
    /// @param level the level entity to process
    /// @return a LevelDetailsDto containing all level data and statistics
    /// @throws IllegalArgumentException if the level is null
    public LevelDetailsDto toDetails(final Level level) {
        if (level == null) {
            throw new IllegalArgumentException("Level cannot be null");
        }
        final LevelService.LevelStats stats = levelService.getLevelStats(level);
        final ClearConditionDto clearConditionDto = toClearConditionDto(level.getClearCondition());

        return new LevelDetailsDto(
                level.getId(),
                level.getTitle(),
                level.getDescription(),
                level.getCreatorSwitchId(),
                level.getWorldLayer(),
                level.getObjectLayer(),
                stats.players(),
                stats.playersThatCompleted(),
                stats.ratio(),
                clearConditionDto,
                level.getThumbnailUrl());
    }

    /// Converts a Level entity into a summary DTO including statistics.
    ///
    /// @param level the level entity to process
    /// @return a LevelSummaryDto containing summary data and statistics
    public LevelSummaryDto toSummary(final Level level) {
        final LevelService.LevelStats stats = levelService.getLevelStats(level);
        return new LevelSummaryDto(
                level.getId(),
                level.getTitle(),
                resolveCreatorName(level.getCreatorSwitchId()),
                level.isPublished(),
                !level.needsRecompletionBeforePublish(),
                stats.players(),
                stats.playersThatCompleted(),
                stats.ratio(),
                level.getThumbnailUrl());
    }

    /// Converts a Level entity into a play DTO containing world and object layers.
    ///
    /// @param level the level entity to process
    /// @return a LevelPlayDto ready for client consumption
    public LevelPlayDto toPlay(final Level level) {
        final List<ObjectLayerObjectDto> objDtos = level.getObjectLayer().getObjects().entrySet().stream()
                .map(e -> new ObjectLayerObjectDto(
                        e.getKey().getX(),
                        e.getKey().getY(),
                        e.getValue().getType(),
                        e.getValue().getContent()))
                .collect(Collectors.toList());

        return new LevelPlayDto(
                level.getWorldLayer(),
                new ObjectLayerDto(objDtos),
                toClearConditionDto(level.getClearCondition()));
    }
}