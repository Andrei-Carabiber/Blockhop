package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    @BeforeEach
    void setUp() {
        mockClearCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
        mockLevel = new Level("Test Level", CREATOR_ID, "description",
                new WorldLayer(), new ObjectLayer(), mockClearCondition);
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5));
    }

    @Nested
    @DisplayName("When resolving creator name")
    class WhenResolvingCreatorName {

        @Test
        @DisplayName("resolveCreatorName should return part before @ for email usernames")
        void testResolveCreatorNameWithEmail() {
            when(userRepository.findById(CREATOR_ID))
                    .thenReturn(Optional.of(new User(CREATOR_ID, EMAIL)));

            assertThat(levelMapper.resolveCreatorName(CREATOR_ID)).isEqualTo(USERNAME);
        }

        @Test
        @DisplayName("resolveCreatorName should return full username when not an email")
        void testResolveCreatorNameWithPlainUsername() {
            when(userRepository.findById(CREATOR_ID))
                    .thenReturn(Optional.of(new User(CREATOR_ID, USERNAME)));

            assertThat(levelMapper.resolveCreatorName(CREATOR_ID)).isEqualTo(USERNAME);
        }

        @Test
        @DisplayName("resolveCreatorName should return creatorSwitchId when user not found")
        void testResolveCreatorNameUserNotFound() {
            when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());

            assertThat(levelMapper.resolveCreatorName(CREATOR_ID)).isEqualTo(CREATOR_ID);
        }
    }

    @Nested
    @DisplayName("When converting to ClearConditionDto")
    class WhenConvertingToClearConditionDto {


        @Test
        @DisplayName("toClearConditionDto should return correct DTO for valid condition")
        void testToClearConditionDtoValid() {
            final ClearConditionDto dto = levelMapper.toClearConditionDto(mockClearCondition);

            assertThat(dto.type()).isEqualTo(ClearConditionType.COLLECT_COINS.toString());
            assertThat(dto.targetValue()).isEqualTo(5);
        }
    }

    @Nested
    @DisplayName("When converting to LevelDetailsDto")
    class WhenConvertingToDetails {


        @Test
        @DisplayName("toDetails should return correct DTO for valid level")
        void testToDetailsValid() {
            final var dto = levelMapper.toDetails(mockLevel);

            assertThat(dto.title()).isEqualTo("Test Level");
            assertThat(dto.creatorId()).isEqualTo(CREATOR_ID);
        }
    }

    @Nested
    @DisplayName("When converting to LevelSummaryDto")
    class WhenConvertingToSummary {

        @Test
        @DisplayName("toSummary should return correct stats")
        void testToSummaryStats() {
            when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());

            final LevelSummaryDto dto = levelMapper.toSummary(mockLevel);

            assertThat(dto.playersPlayed()).isEqualTo(10);
            assertThat(dto.playersCompleted()).isEqualTo(5);
        }

        @Test
        @DisplayName("toSummary should have completedByCreator true when level does not need recompletion")
        void testToSummaryCompletedByCreatorTrue() {
            mockLevel.setNeedsRecompletionBeforePublish(false);
            when(userRepository.findById(CREATOR_ID)).thenReturn(Optional.empty());

            final LevelSummaryDto dto = levelMapper.toSummary(mockLevel);

            assertThat(dto.completedByCreator()).isTrue();
        }

        @Nested
        @DisplayName("When converting to LevelPlayDto")
        class WhenConvertingToPlay {

            @Test
            @DisplayName("toPlay should return correct world and object layers")
            void testToPlayValid() {
                final LevelPlayDto dto = levelMapper.toPlay(mockLevel);

                assertThat(dto.worldLayer()).isEqualTo(mockLevel.getWorldLayer());
                assertThat(dto.objectLayer()).isNotNull();
                assertThat(dto.clearCondition()).isNotNull();
            }
        }
    }
}