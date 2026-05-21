package ch.usi.inf.bsc.sa4.blockhop.controller;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSearchCriteriaDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelOrderType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelSortType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelSearchService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelMapperCoordinator;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

/// REST Controller for managing game levels.
/// Provides endpoints for creating, retrieving, publishing,
/// and managing level metadata and thumbnails.
@RestController
@RequestMapping("/levels")
public class LevelController {

    /// Constant for max long value
    private static final long MAXVALUE = Long.MAX_VALUE;

    /// Service handling the business logic for levels
    private final LevelService levelService;

    /// Mapper responsible for converting Level entities to DTOs.
    private final LevelMapper levelMapper;

    /// Service handling the business logic for search
    private final LevelSearchService levelSearchService;

    /// Coordinator responsible for orchestrating external metadata for mappings
    private final LevelMapperCoordinator levelMapperCoordinator;

    /// Constructs a new LevelController with required dependencies.
    ///
    /// @param levelService the service used for level operations
    /// @param levelMapper the repository used for user lookups
    @Autowired
    public LevelController(final LevelService levelService, final LevelMapper levelMapper, final LevelSearchService levelSearchService, final LevelMapperCoordinator levelMapperCoordinator) {
        this.levelService = levelService;
        this.levelMapper = levelMapper;
        this.levelSearchService = levelSearchService;
        this.levelMapperCoordinator = levelMapperCoordinator;
    }

    /// Creates a new level based on the provided details.
    ///
    /// @param level          a CreateLevelDto containing the level's title,
    ///                       creator ID, description, world layer,
    ///                       object layer, and clear condition
    ///
    /// @param authentication the OAuth2 authentication token of the creato
    /// @return ResponseEntity containing a CreateLevelDto representing the newly
    ///         created level
    @PostMapping
    public ResponseEntity<CreateLevelDto> createLevel(
            @RequestBody final CreateLevelDto level,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();

        final Level created = levelService.createLevel(
                userId,
                level);

        final CreateLevelDto response = new CreateLevelDto(
                created.getId(),
                created.getTitle(),
                created.getDescription(),
                levelMapper.toClearConditionDto(created.getClearCondition()),
                created.getTheme(),
                created.getCheckpoints());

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
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.of(userId)))
                .collect(Collectors.toList());
        return ResponseEntity.ok(levels);
    }

    /// Gets all levels that have been published.
    ///
    /// @return ResponseEntity with:
    /// - 200 OK and a list of LevelSummaryDto for all published levels
    @GetMapping
    public ResponseEntity<List<LevelSummaryDto>> getPublishedLevels(
            @RequestParam(defaultValue = "ATTEMPTS") final LevelSortType sortBy,
            @RequestParam(defaultValue = "DESC") final LevelOrderType order) {

        final List<LevelSummaryDto> summaryList = levelService.getPublishedLevels(sortBy, order).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.empty()))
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
    public ResponseEntity<LevelDetailsDto> getLevel(@PathVariable("id") final String levelId, final OAuth2AuthenticationToken authentication) {
        final Level level = levelService.getLevelById(levelId);
        final String userId = authentication.getPrincipal().getName();
        return ResponseEntity.ok(levelMapperCoordinator.buildDetails(level, Optional.of(userId)));
    }

    /// Updates the properties of an existing unpublished level.
    ///
    /// @param levelId        the unique ID of the level to update
    /// @param dto            an UpdateLevelPropertiesDto with the
    ///                       new title, description, and condition
    /// @param authentication the OAuth2 authentication token of the requesting user
    /// @return ResponseEntity with:
    /// - 200 OK and the updated LevelDetailsDto if the update succeeds
    /// - 403 Forbidden if the user is not the creator or the level is already published
    /// - 404 Not Found if the level does not exist
    @PatchMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> updateLevel(
            @PathVariable("id") final String levelId,
            @RequestBody final UpdateLevelPropertiesDto dto,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();

        final Level updated = levelService.updateLevelProperties(
                levelId,
                userId,
                dto);

        return ResponseEntity.ok(levelMapperCoordinator.buildDetails(updated, Optional.of(userId)));
    }

    /// Duplicates an existing level.
    ///
    /// @param levelId        the level's unique ID to duplicate
    /// @param authentication the OAuth2 authentication token of the requesting user
    /// @return ResponseEntity with:
    /// - 201 Created and LevelDetailsDto of the duplicated level if successful
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<LevelDetailsDto> duplicateLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        final Level original = levelService.getLevelById(levelId);
        final Level copy = levelService.duplicateOwnLevel(original, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(levelMapperCoordinator.buildDetails(copy, Optional.of(userId)));
    }

    /// Deletes an existing level.
    ///
    /// @param levelId        the level's unique ID to duplicate
    /// @param authentication the OAuth2 authentication token of the requesting user
    /// @return ResponseEntity with:
    /// - 200 OK
    /// - 403 Forbidden if the user is not the owner of the original level
    /// - 404 Not Found if the original level does not exist
    @DeleteMapping("/{id}")
    public ResponseEntity<LevelDetailsDto> deleteLevel(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        levelService.deleteOwnLevel(levelId, userId);
        return ResponseEntity.ok().build();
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
    /// - 403 Forbidden if the user is not the creator of the level
    ///                 or level cannot be unpublished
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
    /// @param levelId        the unique ID of the level
    ///                       for which the thumbnail is uploaded
    /// @param thumbnail the thumbnail of the level
    /// @param authentication the OAuth2 authentication token of the requesting user
    /// @return ResponseEntity with:
    /// - 200 OK if the thumbnail was successfully uploaded
    /// - 403 Forbidden if the user is not the creator of the level,
    ///                 if level cannot be published,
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
        final Level level = levelService.getLevelForPlay(levelId, userId);
        return ResponseEntity.ok(levelMapper.toPlay(level));
    }



    /// Returns the summary data for levels meeting the search criteria
    /// Each level returned is published and if no criteria are specified
    /// it just returns the published levels
    ///
    /// @param minClearRate   the minimum of the ratio of completions to attempts
    /// @param maxClearRate   the maximum of the ratio of completions to attempts
    /// @param minAttempts    the minimum attempts
    /// @param maxAttempts    the maximum attempts
    /// @param themes         the level themes encoded as a comma separated string
    /// @param q              the free text query to match the description
    /// @param maxResults     the maximum number of results
    /// @return ResponseEntity with:
    /// - 200 OK and a list of LevelSummaryDto containing the filtered levels
    /// - 400 Bad request if the level criteria are not valid
    @GetMapping("/search")
    public ResponseEntity<List<LevelSummaryDto>> getSearchedLevels(
            @RequestParam(defaultValue = "0", required = false) final double minClearRate,
            @RequestParam(defaultValue = "1", required = false) final double maxClearRate,
            @RequestParam(defaultValue = "0", required = false) final long minAttempts,
            @RequestParam(defaultValue = MAXVALUE+"", required = false) final long maxAttempts,
            @RequestParam(defaultValue = "GROUND,DIRT,SNOW,STONE,CASTLE,SAND",required = false) final String themes,
            @RequestParam(defaultValue = "",required = false) final String q,
            @RequestParam(defaultValue = "200", required = false) final int maxResults
    ){

        final List<LevelTheme> themesEnum = LevelTheme.fromCommaSeparated(themes);

        final LevelSearchCriteriaDTO searchCriteriaDTO = new LevelSearchCriteriaDTO(minClearRate, maxClearRate, minAttempts, maxAttempts, themesEnum, q, maxResults);
        final List<Level> filteredLevels = levelSearchService.searchLevels(searchCriteriaDTO);

        return ResponseEntity.ok(filteredLevels.stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.empty()))
                .collect(Collectors.toList()));
    }


    /// Returns a random level meeting the search criteria
    ///
    ///
    /// @param minClearRate   the minimum of the ratio of completions to attempts
    /// @param maxClearRate   the maximum of the ratio of completions to attempts
    /// @param minAttempts    the minimum attempts
    /// @param maxAttempts    the maximum attempts
    /// @param themes         the level themes encoded as a comma separated string
    /// @param q              the free text query to match the description
    /// @param maxResults     the maximum number of results
    /// @return ResponseEntity with:
    /// - 200 OK and a LevelPlayDTO containing the playable level
    /// - 400 Bad request if the level criteria are not valid
    @GetMapping("/search/random")
    public ResponseEntity<LevelPlayDto> getRandomSearchedLevel(
            @RequestParam(defaultValue = "0", required = false) final double minClearRate,
            @RequestParam(defaultValue = "1", required = false) final double maxClearRate,
            @RequestParam(defaultValue = "0", required = false) final long minAttempts,
            @RequestParam(defaultValue = MAXVALUE+"", required = false) final long maxAttempts,
            @RequestParam(defaultValue = "GROUND,DIRT,SNOW,STONE,CASTLE,SAND",required = false) final String themes,
            @RequestParam(defaultValue = "",required = false) final String q,
            @RequestParam(defaultValue = "200", required = false) final int maxResults
    ){

        final List<LevelTheme> themesEnum = LevelTheme.fromCommaSeparated(themes);

        final LevelSearchCriteriaDTO searchCriteriaDTO = new LevelSearchCriteriaDTO(minClearRate, maxClearRate, minAttempts, maxAttempts, themesEnum, q, maxResults);
        final Optional<Level> randomLevel = levelSearchService.pickRandomMatch(searchCriteriaDTO, System.currentTimeMillis());

        return randomLevel
                .map(level -> ResponseEntity.ok(levelMapper.toPlay(level)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}