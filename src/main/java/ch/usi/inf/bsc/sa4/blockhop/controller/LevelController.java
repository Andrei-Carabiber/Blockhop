package ch.usi.inf.bsc.sa4.blockhop.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;

@RestController
@RequestMapping("/levels")
public class LevelController {

    private final LevelService levelService;

    @Autowired
    public LevelController(LevelService levelService) {
        this.levelService = levelService;
    }

    /// Creates a new level based on the provided details.
    ///
    /// @param dto a CreateLevelDto containing the level's title, creator ID,
    ///            description, world layer, object layer, and clear condition
    /// @return ResponseEntity containing a CreateLevelDto representing the newly
    ///         created level
    ///
    @PostMapping
    public ResponseEntity<CreateLevelDto> createLevel(@RequestBody CreateLevelDto dto) {

        Level created = levelService.createLevel(
                dto.title(),
                dto.creatorId(),
                dto.description(),
                dto.worldLayer(),
                dto.objectLayer(),
                dto.clearCondition());

        CreateLevelDto response = new CreateLevelDto(
                created.getTitle(),
                created.getCreatorSwitchId(),
                created.getDescription(),
                created.getWorldLayer(),
                created.getObjectLayer(),
                created.getClearCondition());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /// Gets all levels that have been published.
    ///
    /// @return ResponseEntity with:
    /// - 200 OK and a list of LevelSummaryDto for all published levels
    /// - An empty list if no levels are published *
    @GetMapping
    public ResponseEntity<List<LevelSummaryDto>> getPublishedLevels() {
        List<LevelSummaryDto> summaryList = levelService.getPublishedLevels().stream()
                .map(level -> new LevelSummaryDto(
                        level.getId(),
                        level.getTitle(),
                        level.getCreatorSwitchId(),
                        level.getPlayersPlayed(),
                        level.getPlayersCompleted(),
                        level.getClearRate(),
                        level.getThumbnailUrl()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(summaryList);
    }

    /// Returns a level by its unique identifier.
    ///
    /// @param id the identifier of the level to retrieve
    /// @return ResponseEntity with:
    /// - 200 OK and the Level if found
    /// - 404 Not Found if not
    ///
    @GetMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> getLevel(@PathVariable String id) {

        Level level = levelService.getLevelById(id);
        if (level == null) {
            return ResponseEntity.notFound().build();
        }
        LevelDetailsDto details = new LevelDetailsDto(
                level.getId(),
                level.getTitle(),
                level.getDescription(),
                level.getCreatorSwitchId(),
                level.getWorldLayer(),
                level.getObjectLayer(),
                level.getPlayersPlayed(),
                level.getPlayersCompleted(),
                level.getClearRate());

        return ResponseEntity.ok(details);
    }

    /// Updates the title and description of an existing unpublished level
    ///
    /// @param id  the unique ID of the level to update
    /// @param dto a UpdateLevelPropertiesDto containing:
    /// - userId: the ID of the user performing the update
    /// - newTitle: the new title for the level
    /// - newDescription: the new description for the level
    ///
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

        Level level = levelService.getLevelById(id);

        if (level == null || !level.getCreatorSwitchId().equals(dto.userId()) || level.isPublished()) {
            return level == null
                    ? ResponseEntity.notFound().build()
                    : ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        boolean success = levelService.updateLevelProperties(
                id,
                dto.userId(),
                dto.newTitle(),
                dto.newDescription());

        if (!success) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        Level updated = levelService.getLevelById(id);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        LevelDetailsDto details = new LevelDetailsDto(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription(),
                updated.getCreatorSwitchId(),
                updated.getWorldLayer(),
                updated.getObjectLayer(),
                updated.getPlayersPlayed(),
                updated.getPlayersCompleted(),
                updated.getClearRate());

        return ResponseEntity.ok(details);
    }

    /// Duplicates an existing level for its creator.
    ///
    /// @param id     the level's unique ID to duplicate
    /// @param userId the user requesting the copy
    ///
    /// @return ResponseEntity with:
    /// - 201 Created and LevelDetailsDto of the duplicated level if successful
    /// - 403 Forbidden if the user is not the owner of the original level
    /// - 404 Not Found if the original level does not exist
    ///
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<LevelDetailsDto> duplicateLevel(
            @PathVariable String id,
            @RequestParam String userId) {

        Level original = levelService.getLevelById(id);

        if (original == null || !original.getCreatorSwitchId().equals(userId)) {
            return original == null
                    ? ResponseEntity.notFound().build()
                    : ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Level copy = levelService.duplicateOwnLevel(original, userId);
        LevelDetailsDto details = new LevelDetailsDto(
                copy.getId(),
                copy.getTitle(),
                copy.getDescription(),
                copy.getCreatorSwitchId(),
                copy.getWorldLayer(),
                copy.getObjectLayer(),
                copy.getPlayersPlayed(),
                copy.getPlayersCompleted(),
                copy.getClearRate());

        return ResponseEntity.status(HttpStatus.CREATED).body(details);
    }
}
