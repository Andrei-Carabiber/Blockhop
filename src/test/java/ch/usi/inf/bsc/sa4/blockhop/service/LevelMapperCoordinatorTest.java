package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.LevelMapper;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelReactionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    private static final String LEVEL_ID = "level-123";

    /// The constant viewer user ID used across tests.
    private static final String USER_ID = "user-456";

    /// The constant creator user ID used across tests.
    private static final String CREATOR_ID= "creator-789";

    /// Sets up fixtures and coordinator before every test.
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
        lenient().doReturn("level-123").when(sampleLevel).getId();
        lenient().doReturn("creator-789").when(sampleLevel).getCreatorSwitchId();

        sampleStats = mock(LevelService.LevelStats.class);
        sampleUser = mock(User.class);
    }

    /// Tests buildDetails mapping for a logged-in viewer.
    @Test
    @DisplayName("buildDetails should map full info for a logged-in user with reactions")
    void testBuildDetailsWithLoggedInUserAndReactions() {

        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(sampleUser));

        final List<String> favorites = List.of(LEVEL_ID );
        when(sampleUser.getFavorites()).thenReturn(favorites);

        final LevelReaction mockReaction = mock(LevelReaction.class);
        when(mockReaction.getType()).thenReturn(ReactionType.LIKE);
        when(levelReactionService.getLikeOrDislikeByUserForLevel(USER_ID, LEVEL_ID ))
                .thenReturn(Optional.of(mockReaction));

        when(levelReactionService.countReactionsByLevelAndType(LEVEL_ID , ReactionType.LIKE)).thenReturn(10);
        when(levelReactionService.countReactionsByLevelAndType(LEVEL_ID , ReactionType.DISLIKE)).thenReturn(2);
        when(levelReactionService.countReactionsByLevelAndType(LEVEL_ID , ReactionType.FAVORITE)).thenReturn(5);

        final LevelDetailsDto expectedDto = mock(LevelDetailsDto.class);
        final LevelReactionDto expectedReactionDto = new LevelReactionDto(10, 2, 5, ReactionType.LIKE);

        when(levelMapper.toDetails(sampleLevel, sampleStats, Boolean.TRUE, expectedReactionDto))
                .thenReturn(expectedDto);

        final LevelDetailsDto result = levelMapperCoordinator.buildDetails(sampleLevel, Optional.of(USER_ID));

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    /// Tests safe default fields for guest viewers.
    @Test
    @DisplayName("buildDetails should fallback safely for a guest user")
    void testBuildDetailsWithGuestUser() {
        final String levelId = "level-123";

        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);

        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE)).thenReturn(0);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE)).thenReturn(0);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE)).thenReturn(0);

        final LevelDetailsDto expectedDto = mock(LevelDetailsDto.class);
        final LevelReactionDto expectedReactionDto = new LevelReactionDto(0, 0, 0, ReactionType.NONE);

        when(levelMapper.toDetails(sampleLevel, sampleStats, Boolean.FALSE, expectedReactionDto))
                .thenReturn(expectedDto);

        final LevelDetailsDto result = levelMapperCoordinator.buildDetails(sampleLevel, Optional.empty());

        assertNotNull(result);
        verify(userRepository, never()).findById(anyString());
    }

    /// Tests buildSummary returns the creator display name when available
    @Test
    @DisplayName("buildSummary should include creator display name and validation state")
    void testBuildSummaryWithExistingCreator() {
        final String levelId = "level-123";
        final String userId = "user-456";
        final String creatorId = "creator-789";

        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);
        doReturn(Boolean.TRUE).when(levelService).isCreatorReadyToPublish(sampleLevel);

        final User creator = mock(User.class);
        when(creator.getDisplayName()).thenReturn("SuperMario");
        when(userRepository.findById(creatorId)).thenReturn(Optional.of(creator));

        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));
        when(sampleUser.getFavorites()).thenReturn(new ArrayList<>());
        when(levelReactionService.getLikeOrDislikeByUserForLevel(userId, levelId)).thenReturn(Optional.empty());

        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE)).thenReturn(1);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE)).thenReturn(0);
        when(levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE)).thenReturn(1);

        final LevelSummaryDto expectedDto = mock(LevelSummaryDto.class);
        final LevelReactionDto expectedReactionDto = new LevelReactionDto(1, 0, 1, ReactionType.NONE);

        when(levelMapper.toSummary(sampleLevel, sampleStats, "SuperMario", Boolean.TRUE, Boolean.FALSE, expectedReactionDto))
                .thenReturn(expectedDto);

        final LevelSummaryDto result = levelMapperCoordinator.buildSummary(sampleLevel, Optional.of(userId));

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    /// Tests buildSummary falls back to creator ID when profile is missing.
    @Test
    @DisplayName("buildSummary should use creator switch ID as fallback when user record does not exist")
    void testBuildSummaryCreatorNotFoundAndViewerNotFound() {
        when(levelService.getLevelStats(sampleLevel)).thenReturn(sampleStats);
        when(levelService.isCreatorReadyToPublish(sampleLevel)).thenReturn(Boolean.FALSE);

        when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());
        when(levelReactionService.getLikeOrDislikeByUserForLevel(USER_ID, LEVEL_ID)).thenReturn(Optional.empty());

        final LevelSummaryDto expectedDto = mock(LevelSummaryDto.class);
        final LevelReactionDto expectedReactionDto = new LevelReactionDto(0, 0, 0, ReactionType.NONE);

        when(levelMapper.toSummary(sampleLevel, sampleStats, CREATOR_ID, Boolean.FALSE, Boolean.FALSE, expectedReactionDto))
                .thenReturn(expectedDto);

        final LevelSummaryDto result = levelMapperCoordinator.buildSummary(sampleLevel, Optional.of(USER_ID));

        assertNotNull(result);
    }

    /// Tests buildCreateResponse maps a level entity to a response payload.
    @Test
    @DisplayName("buildCreateResponse should extract and format basic creation response elements")
    void testBuildCreateResponse() {
        final ClearCondition mockClearCondition = mock(ClearCondition.class);
        final ClearConditionDto mockConditionDto = mock(ClearConditionDto.class);

        when(sampleLevel.getTitle()).thenReturn("Test Title");
        when(sampleLevel.getDescription()).thenReturn("Test Description");
        when(sampleLevel.getClearCondition()).thenReturn(mockClearCondition);
        when(sampleLevel.getTheme()).thenReturn("GRASS");

        final List<CheckpointPosition> realCheckpointsList = new ArrayList<>();
        when(sampleLevel.getCheckpoints()).thenReturn(realCheckpointsList);

        when(levelMapper.toClearConditionDto(mockClearCondition)).thenReturn(mockConditionDto);

        final CreateLevelDto result = levelMapperCoordinator.buildCreateResponse(sampleLevel);

        assertNotNull(result);
        assertEquals("level-123", result.id());
        assertEquals("Test Title", result.title());
        assertEquals("Test Description", result.description());
        assertEquals(mockConditionDto, result.clearCondition());
        assertEquals("GRASS", result.theme());
        assertEquals(realCheckpointsList, result.checkpoints());
    }

    /// Tests buildPlayData passes level configuration to runner.
    @Test
    @DisplayName("buildPlayData should request level execution dataset from the mapper layer")
    void testBuildPlayData() {
        final LevelPlayDto expectedDto = mock(LevelPlayDto.class);
        when(levelMapper.toPlay(sampleLevel)).thenReturn(expectedDto);

        final LevelPlayDto result = levelMapperCoordinator.buildPlayData(sampleLevel);

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }
}