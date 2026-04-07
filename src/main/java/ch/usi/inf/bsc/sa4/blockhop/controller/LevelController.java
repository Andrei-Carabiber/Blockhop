package ch.usi.inf.bsc.sa4.blockhop.controller;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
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


@RestController
@RequestMapping("/levels")
public class LevelController {

    private final LevelService levelService;
    private final UserRepository userRepository;

    @Autowired
    public LevelController(LevelService levelService, UserRepository userRepository) {
        this.levelService = levelService;
        this.userRepository = userRepository;
    }

    /// Resolves a human-readable display name from a creator's switchId.
    /// Returns the portion of the username before '@' if it is an email address,
    /// otherwise returns the full username. Falls back to the raw switchId if not found.
    ///
    /// @param creatorSwitchId the OAuth subject ID of the creator
    /// @return a display-friendly name
    private String resolveCreatorName(String creatorSwitchId) {
        return userRepository.findById(creatorSwitchId)
                .map(user -> {
                    String username = user.getUsername();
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
    private ClearConditionDto toDto(ClearCondition clearCondition) {
        if (clearCondition == null) {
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
    private LevelDetailsDto toDetails(Level level) {
        if (level == null) {
            throw new IllegalArgumentException("Level cannot be null");
        }

        LevelService.LevelStats stats = levelService.getLevelStats(level);

        ClearConditionDto clearConditionDto = toDto(level.getClearCondition());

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

    /// Returns clearCondition from its DTO
    ///
    /// @param dto the ClearCondition dto
    /// @return the corresponding ClearCondition object or the default if the dto was
    ///         invalid
    /// @throws IllegalArgumentException when dto is null or the Type is not a
    ///                                                                   valid ClearConditionType
    private ClearCondition clearConditionFromDto(ClearConditionDto dto) {
        if (dto == null || dto.type() == null) {
            throw new IllegalArgumentException("ClearCondition DTO is invalid");
        }
        try {
            ClearConditionType type = ClearConditionType.valueOf(dto.type().toUpperCase());
            return new ClearCondition(type, dto.targetValue());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid clear condition type: " + dto.type());
        }
    }

    /// Creates a new level based on the provided details.
    ///
    /// @param level a CreateLevelDto containing the level's title, creator ID (authentication),
    ///                           description, world layer, object layer, and clear condition
    /// @return ResponseEntity containing a CreateLevelDto representing the newly
    ///         created level
    @PostMapping
    public ResponseEntity<CreateLevelDto> createLevel(
        @RequestBody CreateLevelDto level,
        OAuth2AuthenticationToken authentication) {

        ClearCondition clearCondition;
        try {
            clearCondition = clearConditionFromDto(level.clearCondition());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        String userId = authentication.getPrincipal().getName();

        Level created = levelService.createLevel(
            level.title(),
            userId,
            level.description(),
            new WorldLayer(),
            new ObjectLayer(),
            clearCondition);

            CreateLevelDto response = new CreateLevelDto(
                created.getId(),
                created.getTitle(),
                created.getDescription(),
                toDto(created.getClearCondition()));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private Comparator<LevelSummaryDto> getComparator(LevelSortType sortBy, LevelOrderType order) {
        Comparator<LevelSummaryDto> comparator;
        switch (sortBy) {
            case RATIO -> comparator = Comparator.comparing(LevelSummaryDto::clearRate);
            default -> comparator = Comparator.comparing(LevelSummaryDto::playersPlayed);
        }

        return switch (order) {
            case ASC -> comparator;
            case DESC -> comparator.reversed();
        };
    }

    /// Gets all levels (published and unpublished) created by the authenticated user.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with 200 OK and a list of LevelSummaryDto
    @GetMapping("/my")
    public ResponseEntity<List<LevelSummaryDto>> getMyLevels(OAuth2AuthenticationToken authentication) {
        String userId = authentication.getPrincipal().getName();
        List<LevelSummaryDto> levels = levelService.getLevelsCreatedByUser(userId).stream()
                .map(level -> {
                    LevelService.LevelStats stats = levelService.getLevelStats(level);
                    return new LevelSummaryDto(
                            level.getId(),
                            level.getTitle(),
                            resolveCreatorName(level.getCreatorSwitchId()),
                            level.isPublished(),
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
    public ResponseEntity<List<LevelSummaryDto>> getPublishedLevels(@RequestParam(defaultValue = "ATTEMPTS") LevelSortType sortBy,
                                                                    @RequestParam(defaultValue = "DESC") LevelOrderType order) {
        List<LevelSummaryDto> summaryList = levelService.getPublishedLevels().stream().map(level -> {

            LevelService.LevelStats stats = levelService.getLevelStats(level);

            return new LevelSummaryDto(level.getId(), level.getTitle(), resolveCreatorName(level.getCreatorSwitchId()), level.isPublished(), stats.players(),
                    stats.playersThatCompleted(), stats.ratio(), level.getThumbnailUrl());
            })
                .sorted(getComparator(sortBy, order))
                .collect(Collectors.toList());

        return ResponseEntity.ok(summaryList);
    }

    /// Returns a level by its unique identifier.
    ///
    /// @param id the identifier of the level to retrieve
    /// @return ResponseEntity with:
    /// - 200 OK and the Level if found
    /// - 404 Not Found if not
    @GetMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> getLevel(@PathVariable String id) {
        try {
            Level level = levelService.getLevelById(id);
            return ResponseEntity.ok(toDetails(level));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /// Updates the properties of an existing unpublished level
    ///
    /// @param id  the unique ID of the level to update
    /// @param dto a UpdateLevelPropertiesDto containing:
    ///            - authentication: the ID of the user performing the update
    ///            - newTitle: the new title for the level
    ///            - newDescription: the new description for the level
    ///            - newCondition: the new clear condition for the level
    /// @return ResponseEntity with:
    /// - 200 OK and the updated LevelDetailsDto if the update succeeds
    /// - 403 Forbidden if the user is not the creator or the level is already
    ///   published
    /// - 404 Not Found if the level does not exist
    @PatchMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> updateLevel(
        @PathVariable String id,
        @RequestBody UpdateLevelPropertiesDto dto,
        OAuth2AuthenticationToken authentication) {

        String userId = authentication.getPrincipal().getName();
        
        try {
            Level success = levelService.updateLevelProperties(
                id,
                userId,
                dto.newTitle(),
                dto.newDescription(),
                clearConditionFromDto(dto.newCondition()));

            return ResponseEntity.ok(toDetails(success));

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    /// Duplicates an existing level for its creator.
    ///
    /// @param id     the level's unique ID to duplicate
    /// @param authentication the user requesting the copy
    /// @return ResponseEntity with:
    /// - 201 Created and LevelDetailsDto of the duplicated level if successful
    /// - 403 Forbidden if the user is not the owner of the original level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<LevelDetailsDto> duplicateLevel(
            @PathVariable String id, 
            OAuth2AuthenticationToken authentication) {

                try {
                    String userId = authentication.getPrincipal().getName();
                    Level original = levelService.getLevelById(id);
                    Level copy = levelService.duplicateOwnLevel(original, userId);
                    return ResponseEntity.status(HttpStatus.CREATED).body(toDetails(copy));
                } catch (NoSuchElementException e) {
                    return ResponseEntity.notFound().build();
                } catch (SecurityException e) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
    }

    /// Publishes a level, making it visible to all players.
    ///
    /// @param id     the unique ID of the level to publish
    /// @param authentication the ID of the user performing the action
    /// @return ResponseEntity with:
    /// - 200 OK if the level was successfully published
    /// - 403 Forbidden if the user is not the creator of the level or if level cannot be published
    /// - 404 Not Found if the level does not exist
    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishLevel(
            @PathVariable String id,
            OAuth2AuthenticationToken authentication) {

            try {
                String userId = authentication.getPrincipal().getName();
                levelService.publishLevel(id, userId);
            } catch (IllegalStateException | SecurityException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            } catch (NoSuchElementException e) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().build();
    }

    /// Unpublishes a level, hiding it from public listing.
    ///
    /// @param id     the unique ID of the level to unpublish
    /// @param authentication the ID of the user performing the action
    /// @return ResponseEntity with:
    /// - 200 OK if the level was successfully unpublished
    /// - 403 Forbidden if the user is not the creator of the level or level cannot be unpublished
    /// - 404 Not Found if the level does not exist
    @PostMapping("/{id}/unpublish")
    public ResponseEntity<Void> unpublishLevel(
            @PathVariable String id,
            OAuth2AuthenticationToken authentication) {

                try {
                    String userId = authentication.getPrincipal().getName();
                    levelService.unpublishLevel(id, userId);
                } catch (NoSuchElementException e) {
                    return ResponseEntity.notFound().build();
                } catch (SecurityException | IllegalStateException e) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
                return ResponseEntity.ok().build();
    }

    /// Uploads a thumbnail of a level
    ///
    /// @param id     the unique ID of the level for which the thumbnail is uploaded
    /// @param thumbnail    the thumbnail of the level
    /// @return ResponseEntity with:
    /// - 200 OK if the thumbnail was successfully uploaded
    /// - 403 Forbidden if the user is not the creator of the level, if level cannot be published,
    ///                 or the level has already been published
    /// - 404 Not Found if the level does not exist
    @PostMapping("/{id}/thumbnail")
    public ResponseEntity<Void> uploadThumbnail(
            @PathVariable String id,
            @RequestParam("thumbnail") MultipartFile thumbnail,
            OAuth2AuthenticationToken authentication) {

        try {
            String userId = authentication.getPrincipal().getName();
            levelService.uploadThumbnail(id, userId, thumbnail);
        } catch (SecurityException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }
        
    /// Returns the play data for a level if the requesting user is authorized to
    /// play it. A level is playable by everyone if published, or only by its creator
    /// if unpublished.
    ///
    /// @param id     the unique ID of the level to retrieve for play
    /// @param authentication the ID of the user requesting to play
    /// @return ResponseEntity with:
    /// - 200 OK and a LevelPlayDto containing the world layer, object layer, and
    ///   clear condition
    /// - 403 Forbidden if the level is not published and the user is not its creator
    /// - 404 Not Found if the level does not exist
    @GetMapping("/{id}/play")
    public ResponseEntity<LevelPlayDto> getLevelForPlay(
            @PathVariable String id,
            OAuth2AuthenticationToken authentication) {

                try {
                    String userId = authentication.getPrincipal().getName();
                    Level level = levelService.getLevelForPlay(id, userId)
                            .orElseThrow(() -> {
                                try {
                                    levelService.getLevelById(id);
                                    return new SecurityException("Level not accessible");
                                } catch (NoSuchElementException e) {
                                    return new NoSuchElementException("Level not found");
                                }
                            });
        
                    List<ObjectLayerObjectDto> objDtos = level.getObjectLayer().getObjects().entrySet().stream()
                            .map(e -> new ObjectLayerObjectDto(
                                    e.getKey().getX(),
                                    e.getKey().getY(),
                                    e.getValue().getType(),
                                    e.getValue().getContent()))
                            .collect(Collectors.toList());

                    LevelPlayDto dto = new LevelPlayDto(
                            level.getWorldLayer(),
                            new ObjectLayerDto(objDtos),
                            toDto(level.getClearCondition()));
        
                    return ResponseEntity.ok(dto);
        
                } catch (NoSuchElementException e) {
                    return ResponseEntity.notFound().build();
                } catch (SecurityException e) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
    }
}