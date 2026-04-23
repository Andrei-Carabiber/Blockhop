package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

///
/// Unit tests for the LevelMapper component.
/// Verifies DTO conversion logic for Level entities.
///
@SpringBootTest
@DisplayName("The LevelMapper")
class LevelMapperTest {

    /// The LevelMapper under test.
    @Autowired
    private LevelMapper levelMapper;

    /// Mocked level service for stats retrieval.
    @MockitoBean
    private LevelService levelService;

    /// Mocked user repository for creator name resolution.
    @MockitoBean
    private UserRepository userRepository;

    /// A mock level used across tests.
    private Level mockLevel;

    /// A mock clear condition used across tests.
    private ClearCondition mockClearCondition;

    /// The creator switch ID used across tests.
    private static final String CREATOR_ID = "creator-123";

    /// The plain username used across tests.
    private static final String USERNAME = "shasvi";

    /// The email used across tests.
    private static final String EMAIL = "shasvi@example.com";

    ///
    /// Sets up the test fixtures before each test.
    ///
    @BeforeEach
    void setUp() {
        mockClearCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
        mockLevel = new Level("Test Level", CREATOR_ID, "description",
                new WorldLayer(), new ObjectLayer(), mockClearCondition);
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5));
    }

    /// Creates a level with one BOX+COIN_GOLD object at position (1,2).
    private Level createLevelWithObject() {
        final Map<Position, PlacedObject> objects = new ConcurrentHashMap<>();
        objects.put(new Position(1, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD));
        return new Level("Test Level", CREATOR_ID, "description",
                new WorldLayer(), new ObjectLayer(objects), mockClearCondition);
    }

    /// Tests for resolving creator name.
    @Nested
    @DisplayName("When resolving creator name")
            /* default */ class WhenResolvingCreatorName {
        ///
        /// Tests that resolveCreatorName returns the part before @ for email usernames.
        ///
        @Test
        @DisplayName("resolveCreatorName should return part before @ for email usernames")
        void testResolveCreatorNameWithEmail() {
            when(userRepository.findById(CREATOR_ID))
                    .thenReturn(Optional.of(new User(CREATOR_ID, EMAIL)));

            assertThat(levelMapper.resolveCreatorName(CREATOR_ID)).isEqualTo(USERNAME);
        }

        ///
        /// Tests that resolveCreatorName returns the full username when not an email.
        ///
        @Test
        @DisplayName("resolveCreatorName should return full username when not an email")
        void testResolveCreatorNameWithPlainUsername() {
            when(userRepository.findById(CREATOR_ID))
                    .thenReturn(Optional.of(new User(CREATOR_ID, USERNAME)));

            assertThat(levelMapper.resolveCreatorName(CREATOR_ID)).isEqualTo(USERNAME);
        }

        ///
        /// Tests that resolveCreatorName returns the creatorSwitchId when user not found.
        ///
        @Test
        @DisplayName("resolveCreatorName should return creatorSwitchId when user not found")
        void testResolveCreatorNameUserNotFound() {
            when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());

            assertThat(levelMapper.resolveCreatorName(CREATOR_ID)).isEqualTo(CREATOR_ID);
        }
    }

    /// Tests for converting to ClearConditionDto.
    @Nested
    @DisplayName("When converting to ClearConditionDto")
            /* default */ class WhenConvertingToClearConditionDto {

        ///
        /// Tests that toClearConditionDto returns the correct type.
        ///
        @Test
        @DisplayName("toClearConditionDto should return correct type")
        void testToClearConditionDtoType() {
            /* default */final ClearConditionDto dto = levelMapper.toClearConditionDto(mockClearCondition);

            assertThat(dto.type()).isEqualTo(ClearConditionType.COLLECT_COINS.toString());
        }

        ///
        /// Tests that toClearConditionDto returns the correct target value.
        ///
        @Test
        @DisplayName("toClearConditionDto should return correct target value")
        void testToClearConditionDtoValue() {
            /* default */final ClearConditionDto dto = levelMapper.toClearConditionDto(mockClearCondition);

            assertThat(dto.targetValue()).isEqualTo(5);
        }
    }

    /// Tests for converting to LevelDetailsDto.
    @Nested
    @DisplayName("When converting to LevelDetailsDto")
            /* default */ class WhenConvertingToDetails {

        ///
        /// Tests that toDetails returns the correct title.
        ///
        @Test
        @DisplayName("toDetails should return correct title")
        void testToDetailsTitle() {
            /* default */final LevelDetailsDto dto = levelMapper.toDetails(mockLevel);

            assertThat(dto.title()).isEqualTo("Test Level");
        }

        ///
        /// Tests that toDetails returns the correct creatorId.
        ///
        @Test
        @DisplayName("toDetails should return correct creatorId")
        void testToDetailsCreatorId() {
            /* default */final LevelDetailsDto dto = levelMapper.toDetails(mockLevel);

            assertThat(dto.creatorId()).isEqualTo(CREATOR_ID);
        }
    }

    ///
    /// Tests that toSummary returns the correct players played count.
    ///
    @Test
    @DisplayName("toSummary should return correct players played")
    void testToSummaryPlayersPlayed() {
        when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());

        /* default */final LevelSummaryDto dto = levelMapper.toSummary(mockLevel);

        assertThat(dto.playersPlayed()).isEqualTo(10);
    }

    ///
    /// Tests that toSummary returns the correct players completed count.
    ///
    @Test
    @DisplayName("toSummary should return correct players completed")
    void testToSummaryPlayersCompleted() {
        when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());

        /* default */final LevelSummaryDto dto = levelMapper.toSummary(mockLevel);

        assertThat(dto.playersCompleted()).isEqualTo(5);
    }

    /// Tests for converting to LevelPlayDto.
    @Nested
    @DisplayName("When converting to LevelPlayDto")
            /* default */ class WhenConvertingToPlay {

        ///
        /// Tests that toPlay returns the correct world layer.
        ///
        @Test
        @DisplayName("toPlay should return correct world layer")
        void testToPlayWorldLayer() {
            /* default */final LevelPlayDto dto = levelMapper.toPlay(mockLevel);

            assertThat(dto.worldLayer()).isEqualTo(mockLevel.getWorldLayer());
        }

        ///
        /// Tests that toPlay returns a non-null object layer.
        ///
        @Test
        @DisplayName("toPlay should return non-null object layer")
        void testToPlayObjectLayer() {
            /* default */final LevelPlayDto dto = levelMapper.toPlay(mockLevel);

            assertThat(dto.objectLayer()).isNotNull();
        }

        ///
        /// Tests that the ObjectLayerObjectDto list has the correct size.
        ///
        @Test
        @DisplayName("to check the size of the ObjectLayerObjectDto list")
        void testToPlayObjectLayerDtoSize() {
            /* default */final List<ObjectLayerObjectDto> objDtos = levelMapper.toPlay(createLevelWithObject()).objectLayer().objects();

            assertThat(objDtos).hasSize(1);
        }

        ///
        /// Tests that the x value in ObjectLayerObjectDto is correct.
        ///
        @Test
        @DisplayName("to check the x value in the ObjectLayerObjectDto")
        void testToPlayObjectLayerDtoX() {
            /* default */final ObjectLayerObjectDto obj = levelMapper.toPlay(createLevelWithObject()).objectLayer().objects().get(0);

            assertThat(obj.x()).isEqualTo(1);
        }

        ///
        /// Tests that the y value in ObjectLayerObjectDto is correct.
        ///
        @Test
        @DisplayName("to check the y value in the ObjectLayerObjectDto")
        void testToPlayObjectLayerDtoY() {
            /* default */final ObjectLayerObjectDto obj = levelMapper.toPlay(createLevelWithObject()).objectLayer().objects().get(0);

            assertThat(obj.y()).isEqualTo(2);
        }

        ///
        /// Tests that the type value in ObjectLayerObjectDto is correct.
        ///
        @Test
        @DisplayName("to check the type value in the ObjectLayerObjectDto")
        void testToPlayObjectLayerDtoType() {
            /* default */final ObjectLayerObjectDto obj = levelMapper.toPlay(createLevelWithObject()).objectLayer().objects().get(0);

            assertThat(obj.type()).isEqualTo(ObjectType.BOX);
        }

        ///
        /// Tests that the content value in ObjectLayerObjectDto is correct.
        ///
        @Test
        @DisplayName("to check the content value in the ObjectLayerObjectDto")
        void testToPlayObjectLayerDtoContent() {
            /* default */final ObjectLayerObjectDto obj = levelMapper.toPlay(createLevelWithObject()).objectLayer().objects().get(0);

            assertThat(obj.content()).isEqualTo(ObjectType.COIN_GOLD);
        }

        ///
        /// Tests that toPlay returns a non-null clear condition.
        ///
        @Test
        @DisplayName("toPlay should return non-null clear condition")
        void testToPlayClearCondition() {
            /* default */final LevelPlayDto dto = levelMapper.toPlay(mockLevel);

            assertThat(dto.clearCondition()).isNotNull();
        }
    }
}