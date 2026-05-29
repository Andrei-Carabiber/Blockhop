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
import java.util.List;
import java.util.Optional;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSearchCriteriaDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelOrderType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelSortType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelSearchService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelMapperCoordinator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.multipart.MultipartFile;

/// REST Controller for managing game levels.
@RestController
@RequestMapping("/levels")
public class LevelController {

    /// Constant for max long value
    private static final long MAXVALUE = Long.MAX_VALUE;

    /// Service handling the business logic for levels
    private final LevelService levelService;

    /// Service handling the business logic for search
    private final LevelSearchService levelSearchService;

    /// Coordinator responsible for orchestrating external metadata for mappings
    private final LevelMapperCoordinator levelMapperCoordinator;

    /// Constructs a new LevelController with required dependencies.
    @Autowired
    public LevelController(
            final LevelService levelService,
            final LevelSearchService levelSearchService,
            final LevelMapperCoordinator levelMapperCoordinator) {
        this.levelService = levelService;
        this.levelSearchService = levelSearchService;
        this.levelMapperCoordinator = levelMapperCoordinator;
    }

    /// Creates a new level based on the provided details.
    @PostMapping
    public ResponseEntity<CreateLevelDto> createLevel(
            @RequestBody final CreateLevelDto level,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(levelMapperCoordinator.buildCreateResponse(levelService.createLevel(userId, level)));
    }

    /// Gets all levels (published and unpublished) created by the authenticated user.
    @GetMapping("/my")
    public ResponseEntity<List<LevelSummaryDto>> getMyLevels(final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.ok(levelService.getLevelsCreatedByUser(userId).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.of(userId)))
                .toList());
    }

    /// Gets all levels that have been published.
    @GetMapping
    public ResponseEntity<List<LevelSummaryDto>> getPublishedLevels(
            @RequestParam(defaultValue = "ATTEMPTS") final LevelSortType sortBy,
            @RequestParam(defaultValue = "DESC") final LevelOrderType order) {
        return ResponseEntity.ok(levelService.getPublishedLevels(sortBy, order).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.empty()))
                .toList());
    }

    /// Returns a level by its unique identifier.
    @GetMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> getLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.ok(levelMapperCoordinator.buildDetails(
                levelService.getLevelById(levelId), Optional.of(userId)));
    }

    /// Updates the properties of an existing unpublished level.
    @PatchMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> updateLevel(
            @PathVariable("id") final String levelId,
            @RequestBody final UpdateLevelPropertiesDto dto,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.ok(levelMapperCoordinator.buildDetails(
                levelService.updateLevelProperties(levelId, userId, dto), Optional.of(userId)));
    }

    /// Duplicates an existing level.
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<LevelDetailsDto> duplicateLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(levelMapperCoordinator.buildDetails(
                levelService.duplicateOwnLevel(levelService.getLevelById(levelId), userId),
                Optional.of(userId)));
    }

    /// Deletes an existing level.
    @DeleteMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> deleteLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelService.deleteOwnLevel(levelId, userId);
        return ResponseEntity.ok().build();
    }

    /// Publishes a level, making it visible to all players.
    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelService.publishLevel(levelId, userId);
        return ResponseEntity.ok().build();
    }

    /// Unpublishes a level, hiding it from public listing.
    @PostMapping("/{id}/unpublish")
    public ResponseEntity<Void> unpublishLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelService.unpublishLevel(levelId, userId);
        return ResponseEntity.ok().build();
    }

    /// Uploads a thumbnail of a level
    @PostMapping("/{id}/thumbnail")
    public ResponseEntity<Void> uploadThumbnail(
            @PathVariable("id") final String levelId,
            @RequestParam("thumbnail") final MultipartFile thumbnail,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelService.uploadThumbnail(levelId, userId, thumbnail);
        return ResponseEntity.ok().build();
    }

    /// Returns the play data for a level if the requesting user
    /// is authorized to play it.
    /// A level is playable by everyone if published, or only by
    /// its creator if unpublished.
    ///
    /// @param levelId        the unique ID of the level to retrieve for play
    /// @param authentication the OAuth2 authentication token of the requesting user
    /// @return ResponseEntity with:
    /// - 200 OK and a LevelPlayDto containing the world
    ///         layer, object layer, and clear condition
    /// - 403 Forbidden if the level is not published and the user is not its creator
    /// - 404 Not Found if the level does not exist
    @GetMapping("/{id}/play")
    public ResponseEntity<LevelPlayDto> getLevelForPlay(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.ok(levelMapperCoordinator.buildPlayData(
                levelService.getLevelForPlay(levelId, userId)));
    }

    /// Returns the summary data for levels meeting the search criteria
    @GetMapping("/search")
    public ResponseEntity<List<LevelSummaryDto>> getSearchedLevels(
            @RequestParam(defaultValue = "0", required = false) final double minClearRate,
            @RequestParam(defaultValue = "1", required = false) final double maxClearRate,
            @RequestParam(defaultValue = "0", required = false) final long minAttempts,
            @RequestParam(defaultValue = MAXVALUE + "", required = false) final long maxAttempts,
            @RequestParam(defaultValue = "GROUND,DIRT,SNOW,STONE,CASTLE,SAND", required = false) final String themes,
            @RequestParam(defaultValue = "", required = false) final String q,
            @RequestParam(defaultValue = "200", required = false) final int maxResults) {

        final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                minClearRate, maxClearRate, minAttempts, maxAttempts,
                LevelTheme.fromCommaSeparated(themes), q, maxResults);

        return ResponseEntity.ok(levelSearchService.searchLevels(criteria).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.empty()))
                .toList());
    }

    /// Returns a random level meeting the search criteria
    @GetMapping("/search/random")
    public ResponseEntity<LevelPlayDto> getRandomSearchedLevel(
            @RequestParam(defaultValue = "0", required = false) final double minClearRate,
            @RequestParam(defaultValue = "1", required = false) final double maxClearRate,
            @RequestParam(defaultValue = "0", required = false) final long minAttempts,
            @RequestParam(defaultValue = MAXVALUE + "", required = false) final long maxAttempts,
            @RequestParam(defaultValue = "GROUND,DIRT,SNOW,STONE,CASTLE,SAND", required = false) final String themes,
            @RequestParam(defaultValue = "", required = false) final String q,
            @RequestParam(defaultValue = "200", required = false) final int maxResults) {

        final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                minClearRate, maxClearRate, minAttempts, maxAttempts,
                LevelTheme.fromCommaSeparated(themes), q, maxResults);

        return levelSearchService.pickRandomMatch(criteria, System.currentTimeMillis())
                .map(level -> ResponseEntity.ok(levelMapperCoordinator.buildPlayData(level)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}