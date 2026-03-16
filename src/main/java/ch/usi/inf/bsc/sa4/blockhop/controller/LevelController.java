package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.*;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/levels")
public class LevelController {

    private final LevelService levelService;

    @Autowired
    public LevelController(LevelService levelService) {
        this.levelService = levelService;
    }

    /// Returns clearCondition from its DTO
    ///
    /// @param dto the ClearCondition dto
    /// @return the corresponding ClearCondition object or the default if the dto was invalid
    /// @throws IllegalArgumentException when dto is null or the Type is not a valid ClearConditionType
    private static ClearCondition clearConditionFromDto(ClearConditionDto dto) {
        if (dto == null || dto.type() == null) {
            throw new IllegalArgumentException("Invalid clear condition DTO");
        }
        try {
            ClearConditionType type = ClearConditionType.valueOf(dto.type().toUpperCase());
            return new ClearCondition(type, dto.targetValue());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid clear condition DTO");
        }
    }

    /// Creates a new level based on the provided details.
    ///
    /// @param level a CreateLevelDto containing the level's title, creator ID,
    ///                         description, world layer, object layer, and clear condition
    /// @return ResponseEntity containing a CreateLevelDto representing the newly
    ///         created level
    @PostMapping
    public ResponseEntity<CreateLevelDto> createLevel(@RequestBody CreateLevelDto level) {

        ClearCondition clearCondition;
        try {
            clearCondition = clearConditionFromDto(level.clearCondition());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }


        Level created = levelService.createLevel(
                level.title(),
                level.creatorId(),
                level.description(),
                level.worldLayer(),
                level.objectLayer(),
                clearCondition);

        ClearConditionDto responseCondition = new ClearConditionDto(created.getClearCondition().getType().toString(),
                created.getClearCondition().getValue());
        CreateLevelDto response = new CreateLevelDto(
                created.getTitle(),
                created.getCreatorSwitchId(),
                created.getDescription(),
                created.getWorldLayer(),
                created.getObjectLayer(),
                responseCondition);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /// Gets all levels that have been published.
    ///
    /// @return ResponseEntity with:
    /// - 200 OK and a list of LevelSummaryDto for all published levels
    @GetMapping
    public ResponseEntity<List<LevelSummaryDto>> getPublishedLevels() {
        List<LevelSummaryDto> summaryList = levelService.getPublishedLevels().stream().map(level -> {
                    LevelService.LevelStats stats = levelService.getLevelStats(level);

                    return new LevelSummaryDto(level.getId(), level.getTitle(), level.getCreatorSwitchId(), stats.players(),
                            stats.playersThatCompleted(), stats.ratio(), level.getThumbnailUrl());
                })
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

        Level level;

        try {
            level = levelService.getLevelById(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        LevelService.LevelStats stats = levelService.getLevelStats(level);

        ClearConditionDto clearCondition = new ClearConditionDto(level.getClearCondition().getType().toString(),
                level.getClearCondition().getValue());
        LevelDetailsDto details = new LevelDetailsDto(level.getId(), level.getTitle(), level.getDescription(),
                level.getCreatorSwitchId(), level.getWorldLayer(), level.getObjectLayer(), stats.players(),
                stats.playersThatCompleted(), stats.ratio(), clearCondition, level.getThumbnailUrl());

        return ResponseEntity.ok(details);
    }

    /// Updates the title and description of an existing unpublished level
    ///
    /// @param id  the unique ID of the level to update
    /// @param dto a UpdateLevelPropertiesDto containing:
    ///            - userId: the ID of the user performing the update
    ///            - newTitle: the new title for the level
    ///            - newDescription: the new description for the level
    /// @return ResponseEntity with:
    /// - 200 OK and the updated LevelDetailsDto if the update succeeds
    /// - 403 Forbidden if the user is not the creator or the level is already
    ///   published
    /// - 404 Not Found if the level does not exist
    /// - 500 Internal Server Error if the update operation fails *
    @PatchMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> updateLevel(
            @PathVariable String id,
            @RequestBody UpdateLevelPropertiesDto dto) {

        ClearCondition newCondition;
        try {
            newCondition = clearConditionFromDto(dto.newCondition());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }


        boolean success;

        try {
            success = levelService.updateLevelProperties(
                    id,
                    dto.userId(),
                    dto.newTitle(),
                    dto.newDescription(),
                    newCondition);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        if (!success) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Level updated;

        try {
            updated = levelService.getLevelById(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        LevelService.LevelStats stats = levelService.getLevelStats(updated);

        ClearConditionDto updatedClearCondition = new ClearConditionDto(
                updated.getClearCondition().getType().toString(), updated.getClearCondition().getValue());

        LevelDetailsDto details = new LevelDetailsDto(updated.getId(), updated.getTitle(), updated.getDescription(),
                updated.getCreatorSwitchId(), updated.getWorldLayer(), updated.getObjectLayer(), stats.players(),
                stats.playersThatCompleted(), stats.ratio(), updatedClearCondition, updated.getThumbnailUrl());

        return ResponseEntity.ok(details);
    }

    /// Duplicates an existing level for its creator.
    ///
    /// @param id     the level's unique ID to duplicate
    /// @param userId the user requesting the copy
    /// @return ResponseEntity with:
    /// - 201 Created and LevelDetailsDto of the duplicated level if successful
    /// - 403 Forbidden if the user is not the owner of the original level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<LevelDetailsDto> duplicateLevel(
            @PathVariable String id,
            @RequestParam String userId) {

        Level original;
        Level copy;
        try {
            original = levelService.getLevelById(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        try {
            copy = levelService.duplicateOwnLevel(original, userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        LevelService.LevelStats stats = levelService.getLevelStats(copy);
        ClearConditionDto copiedClearCondition = new ClearConditionDto(copy.getClearCondition().getType().toString(),
                copy.getClearCondition().getValue());

        LevelDetailsDto details = new LevelDetailsDto(copy.getId(), copy.getTitle(), copy.getDescription(),
                copy.getCreatorSwitchId(), copy.getWorldLayer(), copy.getObjectLayer(), stats.players(),
                stats.playersThatCompleted(), stats.ratio(), copiedClearCondition, copy.getThumbnailUrl());


        return ResponseEntity.status(HttpStatus.CREATED).body(details);
    }
}
