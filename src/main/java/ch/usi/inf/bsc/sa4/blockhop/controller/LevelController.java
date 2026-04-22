package ch.usi.inf.bsc.sa4.blockhop.controller;

import java.util.List;
import java.util.stream.Collectors;


import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelOrderType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelSortType;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.springframework.web.multipart.MultipartFile;

/// REST Controller for managing game levels.
/// Provides endpoints for creating, retrieving, publishing,
/// and managing level metadata and thumbnails.
@RestController
@RequestMapping("/levels")
public class LevelController {

    /// Service handling the business logic for levels
    private final LevelService levelService;

    /// Repository for accessing user data.
    private final UserRepository userRepository;


    /// Constructs a new LevelController with required dependencies.
    ///
    /// @param levelService the service used for level operations
    /// @param userRepository the repository used for user lookups
    @Autowired
    public LevelController(final LevelService levelService, final UserRepository userRepository) {
        this.levelService = levelService;
        this.userRepository = userRepository;
    }

    /// Resolves a human-readable display name from a creator's switchId.
    /// Returns the portion of the username before '@' if it is an email address,
    /// otherwise returns the full username. Falls back to the raw switchId if not found.
    ///
    /// @param creatorSwitchId the OAuth subject ID of the creator
    /// @return a display-friendly name
    private String resolveCreatorName(final String creatorSwitchId) {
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
    /// @param clearCondition the model to transform.
    /// @return the resulting DTO, or null if the input was null.
    private ClearConditionDto clearConditionToClearConditionDTO(final ClearCondition clearCondition) {
        if (clearCondition == null || clearCondition.getType() == null) {
            throw new IllegalArgumentException("ClearCondition cannot be null");
        }

        return new ClearConditionDto(
                clearCondition.getType().toString(),
                clearCondition.getValue());
    }

    /// Converts a Level entity into a detailed DTO including statistics.
    ///
    /// @param level the level entity to process.
    /// @return a LevelDetailsDto containing all level data and statistics
    private LevelDetailsDto toDetails(final Level level) {
        if (level == null) {
            throw new IllegalArgumentException("Level cannot be null");
        }

        final LevelService.LevelStats stats = levelService.getLevelStats(level);

        final ClearConditionDto clearConditionDto = clearConditionToClearConditionDTO(level.getClearCondition());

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

    /// Creates a new level based on the provided details.
    ///
    /// @param level a CreateLevelDto containing the level's title, creator ID (authentication),
    ///                                                                                                         description, world layer, object layer, and clear condition
    /// @return ResponseEntity containing a CreateLevelDto representing the newly
    ///         created level
    @PostMapping
    public ResponseEntity<CreateLevelDto> createLevel(
            @RequestBody final CreateLevelDto level,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();

        final Level created = levelService.createLevel(
                level.title(),
                userId,
                level.description(),
                level.clearCondition().type(),
                level.clearCondition().targetValue());

        final CreateLevelDto response = new CreateLevelDto(
                created.getId(),
                created.getTitle(),
                created.getDescription(),
                clearConditionToClearConditionDTO(created.getClearCondition()));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /// Gets all levels (published and unpublished) created by the authenticated user.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with 200 OK and a list of LevelSummaryDto
    @GetMapping("/my")
    public ResponseEntity<List<LevelSummaryDto>> getMyLevels(final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        final List<LevelSummaryDto> levels = levelService.getLevelsCreatedByUser(userId).stream()
                .map(level -> {
                    LevelService.LevelStats stats = levelService.getLevelStats(level);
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
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(levels);
    }

    /// Gets all levels that have been published.
    ///
    /// @return ResponseEntity with:
    /// - 200 OK and a list of LevelSummaryDto for all published levels
    @GetMapping
    public ResponseEntity<List<LevelSummaryDto>> getPublishedLevels(@RequestParam(defaultValue = "ATTEMPTS") final LevelSortType sortBy,
                                                                    @RequestParam(defaultValue = "DESC") final LevelOrderType order) {
        final List<LevelSummaryDto> summaryList = levelService.getPublishedLevels(sortBy, order).stream().map(level -> {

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
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(summaryList);
    }

    /// Returns a level by its unique identifier.
    ///
    /// @param levelId the identifier of the level to retrieve
    /// @return ResponseEntity with:
    /// - 200 OK and the Level if found
    /// - 404 Not Found if not
    @GetMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> getLevel(@PathVariable("id") final String levelId) {
        final Level level = levelService.getLevelById(levelId);
        return ResponseEntity.ok(toDetails(level));
    }

    /// Updates the properties of an existing unpublished level
    ///
    /// @param levelId  the unique ID of the level to update
    /// @param dto a UpdateLevelPropertiesDto containing:
    ///        - authentication: the ID of the user performing the update
    ///        - newTitle: the new title for the level
    ///        - newDescription: the new description for the level
    ///        - newCondition: the new clear condition for the level
    /// @return ResponseEntity with:
    /// - 200 OK and the updated LevelDetailsDto if the update succeeds
    /// - 403 Forbidden if the user is not the creator or the level is already
    ///   published
    /// - 404 Not Found if the level does not exist
    @PatchMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> updateLevel(
            @PathVariable("id")  final String levelId,
            @RequestBody final UpdateLevelPropertiesDto dto,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();

        final Level success = levelService.updateLevelProperties(
                levelId,
                userId,
                dto.newTitle(),
                dto.newDescription(),
                dto.newCondition().type(),
                dto.newCondition().targetValue());

        return ResponseEntity.ok(toDetails(success));
    }

    /// Duplicates an existing level for its creator.
    ///
    /// @param levelId             the level's unique ID to duplicate
    /// @param authentication the user requesting the copy
    /// @return ResponseEntity with:
    /// - 201 Created and LevelDetailsDto of the duplicated level if successful
    /// - 403 Forbidden if the user is not the owner of the original level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<LevelDetailsDto> duplicateLevel(
            @PathVariable("id")  final String levelId,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        final Level original = levelService.getLevelById(levelId);
        final Level copy = levelService.duplicateOwnLevel(original, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDetails(copy));
    }

    /// Publishes a level, making it visible to all players.
    ///
    /// @param levelId             the unique ID of the level to publish
    /// @param authentication the ID of the user performing the action
    /// @return ResponseEntity with:
    /// - 200 OK if the level was successfully published
    /// - 403 Forbidden if the user is not the creator of the level
    ///                 or if level cannot be published
    /// - 404 Not Found if the level does not exist
    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {


        final String userId = authentication.getPrincipal().getName();
        levelService.publishLevel(levelId, userId);
        return ResponseEntity.ok().build();
    }

    /// Unpublishes a level, hiding it from public listing.
    ///
    /// @param levelId            the unique ID of the level to unpublish
    /// @param authentication the ID of the user performing the action
    /// @return ResponseEntity with:
    /// - 200 OK if the level was successfully unpublished
    /// - 403 Forbidden if the user is not the creator of the level or level cannot be unpublished
    /// - 404 Not Found if the level does not exist
    @PostMapping("/{id}/unpublish")
    public ResponseEntity<Void> unpublishLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {


        final String userId = authentication.getPrincipal().getName();
        levelService.unpublishLevel(levelId, userId);
        return ResponseEntity.ok().build();
    }

    /// Uploads a thumbnail of a level
    ///
    /// @param levelId        the unique ID of the level for which the thumbnail is uploaded
    /// @param thumbnail the thumbnail of the level
    /// @return ResponseEntity with:
    /// - 200 OK if the thumbnail was successfully uploaded
    /// - 403 Forbidden if the user is not the creator of the level, if level cannot be published,
    ///                 or the level has already been published
    /// - 404 Not Found if the level does not exist
    @PostMapping("/{id}/thumbnail")
    public ResponseEntity<Void> uploadThumbnail(
            @PathVariable("id")  final String levelId,
            @RequestParam("thumbnail") final MultipartFile thumbnail,
            final OAuth2AuthenticationToken authentication) {


        final String userId = authentication.getPrincipal().getName();
        levelService.uploadThumbnail(levelId, userId, thumbnail);

        return ResponseEntity.ok().build();
    }

    /// Returns the play data for a level if the requesting user is authorized to
    /// play it. A level is playable by everyone if published, or only by its creator
    /// if unpublished.
    ///
    /// @param levelId             the unique ID of the level to retrieve for play
    /// @param authentication the ID of the user requesting to play
    /// @return ResponseEntity with:
    /// - 200 OK and a LevelPlayDto containing the world layer, object layer, and
    ///   clear condition
    /// - 403 Forbidden if the level is not published and the user is not its creator
    /// - 404 Not Found if the level does not exist
    @GetMapping("/{id}/play")
    public ResponseEntity<LevelPlayDto> getLevelForPlay(
            @PathVariable("id")  final String levelId,
            final OAuth2AuthenticationToken authentication) {

            final String userId = authentication.getPrincipal().getName();
            final Level level = levelService.getLevelForPlay(levelId, userId);

            final List<ObjectLayerObjectDto> objDtos = level.getObjectLayer().getObjects().entrySet().stream()
                    .map(e -> new ObjectLayerObjectDto(
                            e.getKey().getX(),
                            e.getKey().getY(),
                            e.getValue().getType(),
                            e.getValue().getContent()))
                    .collect(Collectors.toList());

            final LevelPlayDto dto = new LevelPlayDto(
                    level.getWorldLayer(),
                    new ObjectLayerDto(objDtos),
                    clearConditionToClearConditionDTO(level.getClearCondition()));

            return ResponseEntity.ok(dto);
    }
}