package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.LevelMapper;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.*;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/// Unit tests for the LevelMapperCoordinator component. Verifies coordinating
/// logic and mapping structures for level metadata, statistics, and reactions.
class LevelMapperCoordinatorTest {

    /// The LevelService mock dependency.
    private LevelService levelService;

    /// The LevelReactionService mock dependency.
    private LevelReactionService levelReactionService;

    /// The UserRepository mock dependency.
    private UserRepository userRepository;

    /// The LevelMapper mock dependency.
    private LevelMapper levelMapper;

    /// The LevelMapperCoordinator instance under test.
    private LevelMapperCoordinator levelMapperCoordinator;

    /// A mock level entity used across tests.
    private Level sampleLevel;

    /// A mock level statistics object used across tests.
    private LevelService.LevelStats sampleStats;

    /// A mock user entity used across tests.
    private User sampleUser;

    /// The constant level ID used across tests.
    private final String levelId = "level-123";

    /// The constant viewer user ID used across tests.
    private final String userId = "user-456";

    /// The constant creator user ID used across tests.
    private final String creatorId = "creator-789";

    /// Sets up the test fixtures and explicitly initializes the coordinator before each test.
    @BeforeEach
    void setUp() {
        levelService = mock(LevelService.class);
        levelReactionService = mock(LevelReactionService.class);
        userRepository = mock(UserRepository.class);
        levelMapper = mock(LevelMapper.class);

        levelMapperCoordinator = new LevelMapperCoordinator(
                levelService,
                levelReactionService,
                userRepository,
                levelMapper
        );

        sampleLevel = mock(Level.class);
        lenient().when(sampleLevel.getId()).thenReturn(levelId);
        lenient().when(sampleLevel.getCreatorSwitchId()).thenReturn(creatorId);

        sampleStats = mock(LevelService.LevelStats.class);
        sampleUser = mock(User.class);
    }

    /// Tests that buildDetails maps full info correctly when the viewer is logged in.
    @Test
    @DisplayName("buildDetails should map full info for a logged-in user with reactions")
    void testBuildDetailsWithLoggedInUserAndReactions() {
        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));

        List<String> favorites = List.of(levelId);
        when(sampleUser.getFavorites()).thenReturn(favorites);

        LevelReaction mockReaction = mock(LevelReaction.class);
        when(mockReaction.getType()).thenReturn(ReactionType.LIKE);
        when(levelReactionService.getLikeOrDislikeByUserForLevel(userId, levelId))
                .thenReturn(Optional.of(mockReaction));

        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE)).thenReturn(10);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE)).thenReturn(2);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE)).thenReturn(5);

        LevelDetailsDto expectedDto = mock(LevelDetailsDto.class);
        LevelReactionDto expectedReactionDto = new LevelReactionDto(10, 2, 5, ReactionType.LIKE);

        when(levelMapper.toDetails(sampleLevel, sampleStats, true, expectedReactionDto))
                .thenReturn(expectedDto);

        LevelDetailsDto result = levelMapperCoordinator.buildDetails(sampleLevel, Optional.of(userId));

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    /// Tests that buildDetails defaults fields safely when a guest user views the level.
    @Test
    @DisplayName("buildDetails should fallback safely for a guest user")
    void testBuildDetailsWithGuestUser() {
        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);

        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE)).thenReturn(0);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE)).thenReturn(0);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE)).thenReturn(0);

        LevelDetailsDto expectedDto = mock(LevelDetailsDto.class);
        LevelReactionDto expectedReactionDto = new LevelReactionDto(0, 0, 0, ReactionType.NONE);

        when(levelMapper.toDetails(sampleLevel, sampleStats, false, expectedReactionDto))
                .thenReturn(expectedDto);

        LevelDetailsDto result = levelMapperCoordinator.buildDetails(sampleLevel, Optional.empty());

        assertNotNull(result);
        verify(userRepository, never()).findById(anyString());
    }

    /// Tests that buildSummary returns the creator's real display name when the user profile exists.
    @Test
    @DisplayName("buildSummary should include creator display name and validation state")
    void testBuildSummaryWithExistingCreator() {
        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);
        when(levelService.isCreatorReadyToPublish(sampleLevel)).thenReturn(true);

        User creator = mock(User.class);
        when(creator.getDisplayName()).thenReturn("SuperMario");
        when(userRepository.findById(creatorId)).thenReturn(Optional.of(creator));

        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(sampleUser.getFavorites()).thenReturn(new ArrayList<>());
        when(levelReactionService.getLikeOrDislikeByUserForLevel(userId, levelId)).thenReturn(Optional.empty());

        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE)).thenReturn(1);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE)).thenReturn(0);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE)).thenReturn(1);

        LevelSummaryDto expectedDto = mock(LevelSummaryDto.class);
        LevelReactionDto expectedReactionDto = new LevelReactionDto(1, 0, 1, ReactionType.NONE);

        when(levelMapper.toSummary(sampleLevel, sampleStats, "SuperMario", true, false, expectedReactionDto))
                .thenReturn(expectedDto);

        LevelSummaryDto result = levelMapperCoordinator.buildSummary(sampleLevel, Optional.of(userId));

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    /// Tests that buildSummary uses the creator ID as a fallback when the user record cannot be found.
    @Test
    @DisplayName("buildSummary should use creator switch ID as fallback when user record does not exist")
    void testBuildSummaryCreatorNotFoundAndViewerNotFound() {
        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);
        when(levelService.isCreatorReadyToPublish(sampleLevel)).thenReturn(false);

        when(userRepository.findById(creatorId)).thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        when(levelReactionService.getLikeOrDislikeByUserForLevel(userId, levelId)).thenReturn(Optional.empty());

        LevelSummaryDto expectedDto = mock(LevelSummaryDto.class);
        LevelReactionDto expectedReactionDto = new LevelReactionDto(0, 0, 0, ReactionType.NONE);

        when(levelMapper.toSummary(sampleLevel, sampleStats, creatorId, false, false, expectedReactionDto))
                .thenReturn(expectedDto);

        LevelSummaryDto result = levelMapperCoordinator.buildSummary(sampleLevel, Optional.of(userId));

        assertNotNull(result);
    }

    /// Tests that buildCreateResponse converts a level entity into a creation response payload.
    @Test
    @DisplayName("buildCreateResponse should extract and format basic creation response elements")
    void testBuildCreateResponse() {
        ClearCondition mockClearCondition = mock(ClearCondition.class);
        ClearConditionDto mockConditionDto = mock(ClearConditionDto.class);

        when(sampleLevel.getTitle()).thenReturn("Test Title");
        when(sampleLevel.getDescription()).thenReturn("Test Description");
        when(sampleLevel.getClearCondition()).thenReturn(mockClearCondition);
        when(sampleLevel.getTheme()).thenReturn("GRASS");

        List<CheckpointPosition> realCheckpointsList = new ArrayList<>();
        when(sampleLevel.getCheckpoints()).thenReturn(realCheckpointsList);

        when(levelMapper.toClearConditionDto(mockClearCondition)).thenReturn(mockConditionDto);

        CreateLevelDto result = levelMapperCoordinator.buildCreateResponse(sampleLevel);

        assertNotNull(result);
        assertEquals(levelId, result.id());
        assertEquals("Test Title", result.title());
        assertEquals("Test Description", result.description());
        assertEquals(mockConditionDto, result.clearCondition());
        assertEquals("GRASS", result.theme());
        assertEquals(realCheckpointsList, result.checkpoints());
    }

    /// Tests that buildPlayData passes the correct operational level configuration details to the runner.
    @Test
    @DisplayName("buildPlayData should request level execution dataset from the mapper layer")
    void testBuildPlayData() {
        LevelPlayDto expectedDto = mock(LevelPlayDto.class);
        when(levelMapper.toPlay(sampleLevel)).thenReturn(expectedDto);

        LevelPlayDto result = levelMapperCoordinator.buildPlayData(sampleLevel);

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }
}