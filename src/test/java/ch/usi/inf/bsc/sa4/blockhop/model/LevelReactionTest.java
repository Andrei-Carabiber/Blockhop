package ch.usi.inf.bsc.sa4.blockhop.model;

import java.lang.reflect.Constructor;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/// Tests for the LevelReaction model class.
@DisplayName("In the LevelReaction class")
class LevelReactionTest {

    /// Sample user ID used across tests.
    private static final String USER_ID = "user-123";

    /// Sample level ID used across tests.
    private static final String LEVEL_ID = "level-abc";

    /// Sample persisted (Mongo) id used across tests.
    private static final String PERSISTED_ID = "persisted-id-1";

    /// Sample reaction time used across tests.
    private static final LocalDateTime REACTION_TIME = LocalDateTime.of(2026, 5, 10, 12, 0);

    /// The LevelReaction instance used in tests.
    private LevelReaction reaction;

    @BeforeEach
    void setUp() {
        reaction = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
    }

    ///
    /// Invokes the private @PersistenceCreator constructor via reflection.
    /// This mirrors what Spring Data MongoDB does when rebuilding a document.
    ///
    private static LevelReaction newPersistedReaction(
            final String id,
            final String userId,
            final String levelId,
            final ReactionType type,
            final LocalDateTime reactionTime) {
        try {
            final Constructor<LevelReaction> ctor = LevelReaction.class.getDeclaredConstructor(
                    String.class, String.class, String.class, ReactionType.class, LocalDateTime.class);
            ctor.setAccessible(true);
            return ctor.newInstance(id, userId, levelId, type, reactionTime);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke private LevelReaction constructor", e);
        }
    }

    /// Tests for the public constructor and validation rules.
    @Nested
    @DisplayName("constructor")
    class ConstructorTests {

        @Test
        @DisplayName("creates a reaction with the given fields")
        void createsReactionWithGivenFields() {
            Assertions.assertAll(
                    () -> Assertions.assertEquals(USER_ID, reaction.getUserId()),
                    () -> Assertions.assertEquals(LEVEL_ID, reaction.getLevelId()),
                    () -> Assertions.assertEquals(ReactionType.LIKE, reaction.getType()),
                    () -> Assertions.assertEquals(REACTION_TIME, reaction.getReactionTime())
            );
        }

        @Test
        @DisplayName("a freshly created reaction has no id")
        void freshReactionHasNoId() {
            Assertions.assertNull(reaction.getId());
        }

        @Test
        @DisplayName("throws IllegalArgumentException when userId is blank")
        void throwsWhenUserIdBlank() {
            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> new LevelReaction("   ", LEVEL_ID, ReactionType.LIKE, REACTION_TIME)
            );
        }

        @Test
        @DisplayName("throws IllegalArgumentException when levelId is blank")
        void throwsWhenLevelIdBlank() {
            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> new LevelReaction(USER_ID, "", ReactionType.LIKE, REACTION_TIME)
            );
        }

        @Test
        @DisplayName("throws IllegalArgumentException when type is null")
        @SuppressWarnings("NullAway")
        void throwsWhenTypeNull() {
            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> new LevelReaction(USER_ID, LEVEL_ID, null, REACTION_TIME)
            );
        }
    }

    /// Tests for the private @PersistenceCreator constructor used by Spring Data MongoDB.
    @Nested
    @DisplayName("@PersistenceCreator constructor")
    class PersistenceCreatorConstructorTests {

        @Test
        @DisplayName("creates a reaction with all five fields including a persisted id")
        void createsReactionWithAllFields() {
            final LevelReaction persisted = newPersistedReaction(
                    PERSISTED_ID, USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(PERSISTED_ID, persisted.getId()),
                    () -> Assertions.assertEquals(USER_ID, persisted.getUserId()),
                    () -> Assertions.assertEquals(LEVEL_ID, persisted.getLevelId()),
                    () -> Assertions.assertEquals(ReactionType.LIKE, persisted.getType()),
                    () -> Assertions.assertEquals(REACTION_TIME, persisted.getReactionTime())
            );
        }
    }

    /// Tests for the getter methods.
    @Nested
    @DisplayName("getters")
    class GetterTests {

        @Test
        @DisplayName("getUserId returns the user id")
        void getUserIdReturnsUserId() {
            Assertions.assertEquals(USER_ID, reaction.getUserId());
        }

        @Test
        @DisplayName("getLevelId returns the level id")
        void getLevelIdReturnsLevelId() {
            Assertions.assertEquals(LEVEL_ID, reaction.getLevelId());
        }

        @Test
        @DisplayName("getType returns the reaction type")
        void getTypeReturnsType() {
            Assertions.assertEquals(ReactionType.LIKE, reaction.getType());
        }

        @Test
        @DisplayName("getReactionTime returns the reaction time")
        void getReactionTimeReturnsReactionTime() {
            Assertions.assertEquals(REACTION_TIME, reaction.getReactionTime());
        }
    }

    /// Tests for toString.
    @Nested
    @DisplayName("toString")
    class ToStringTests {

        @Test
        @DisplayName("contains all fields of the reaction")
        void containsAllFields() {
            final String result = reaction.toString();

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.contains(USER_ID)),
                    () -> Assertions.assertTrue(result.contains(LEVEL_ID)),
                    () -> Assertions.assertTrue(result.contains("LIKE"))
            );
        }
    }

    /// Tests for equals and hashCode when ids are null (transient instances).
    @Nested
    @DisplayName("equals and hashCode (transient, null id)")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("equals returns true for the same instance")
        void equalsReturnsTrueForSameInstance() {
            Assertions.assertEquals(reaction, reaction);
        }

        @Test
        @DisplayName("equals returns true for two reactions with the same fields when both have null id")
        void equalsReturnsTrueWhenBothHaveNullIdAndSameFields() {
            final LevelReaction other = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            Assertions.assertEquals(reaction, other);
        }

        @Test
        @DisplayName("equals returns false when userId differs")
        void equalsReturnsFalseWhenUserIdDiffers() {
            final LevelReaction other = new LevelReaction("other-user", LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            Assertions.assertNotEquals(reaction, other);
        }

        @Test
        @DisplayName("equals returns false when levelId differs")
        void equalsReturnsFalseWhenLevelIdDiffers() {
            final LevelReaction other = new LevelReaction(USER_ID, "other-level", ReactionType.LIKE, REACTION_TIME);
            Assertions.assertNotEquals(reaction, other);
        }

        @Test
        @DisplayName("equals returns false when type differs")
        void equalsReturnsFalseWhenTypeDiffers() {
            final LevelReaction other = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, REACTION_TIME);
            Assertions.assertNotEquals(reaction, other);
        }

        @Test
        @DisplayName("equals returns false when reactionTime differs")
        void equalsReturnsFalseWhenReactionTimeDiffers() {
            final LevelReaction other = new LevelReaction(
                    USER_ID, LEVEL_ID, ReactionType.LIKE,
                    REACTION_TIME.plusHours(1)
            );
            Assertions.assertNotEquals(reaction, other);
        }

        @Test
        @DisplayName("equals returns false when compared to a non-LevelReaction object")
        void equalsReturnsFalseForNonLevelReactionObject() {
            Assertions.assertNotEquals("not a reaction", reaction);
        }

        @Test
        @DisplayName("equals returns false when compared to null")
        void equalsReturnsFalseForNull() {
            Assertions.assertNotEquals(null, reaction);
        }

        @Test
        @DisplayName("hashCode is consistent with equals when both have null id")
        void hashCodeConsistentWithEqualsWhenNullId() {
            final LevelReaction other = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            Assertions.assertEquals(reaction.hashCode(), other.hashCode());
        }

        @Test
        @DisplayName("two reactions of type FAVORITE with the same fields are equal")
        void favoriteReactionsAreEqual() {
            final LevelReaction a = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE, REACTION_TIME);
            final LevelReaction b = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE, REACTION_TIME);
            Assertions.assertAll(
                    () -> Assertions.assertEquals(a, b),
                    () -> Assertions.assertEquals(a.hashCode(), b.hashCode())
            );
        }
    }

    /// Tests for equals and hashCode when at least one id is non-null (persisted instances).
    @Nested
    @DisplayName("equals and hashCode (persisted, non-null id)")
    class EqualsAndHashCodeWithIdTests {

        @Test
        @DisplayName("equals returns true when both ids are non-null and equal, regardless of other fields")
        void equalsReturnsTrueWhenBothIdsEqual() {
            final LevelReaction a = newPersistedReaction(
                    PERSISTED_ID, USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            // Different "business" fields but same persisted id: still equal by id.
            final LevelReaction b = newPersistedReaction(
                    PERSISTED_ID, "other-user", "other-level", ReactionType.DISLIKE, REACTION_TIME.plusDays(1));

            Assertions.assertEquals(a, b);
        }

        @Test
        @DisplayName("equals returns false when both ids are non-null but differ")
        void equalsReturnsFalseWhenIdsDiffer() {
            final LevelReaction a = newPersistedReaction(
                    PERSISTED_ID, USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            final LevelReaction b = newPersistedReaction(
                    "persisted-id-2", USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);

            Assertions.assertNotEquals(a, b);
        }

        @Test
        @DisplayName("equals falls back to field comparison when one id is null and the other is not")
        void equalsFallsBackWhenOneIdIsNull() {
            final LevelReaction persisted = newPersistedReaction(
                    PERSISTED_ID, USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);

            Assertions.assertNotEquals(reaction, persisted);
        }

        @Test
        @DisplayName("hashCode uses the id when it is non-null")
        void hashCodeUsesIdWhenNonNull() {
            final LevelReaction a = newPersistedReaction(
                    PERSISTED_ID, USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            final LevelReaction b = newPersistedReaction(
                    PERSISTED_ID, "other-user", "other-level", ReactionType.DISLIKE, REACTION_TIME.plusDays(1));

            // Same id → same hash, even with different other fields.
            Assertions.assertEquals(a.hashCode(), b.hashCode());
        }

        @Test
        @DisplayName("hashCode differs when ids differ")
        void hashCodeDiffersWhenIdsDiffer() {
            final LevelReaction a = newPersistedReaction(
                    PERSISTED_ID, USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);
            final LevelReaction b = newPersistedReaction(
                    "persisted-id-2", USER_ID, LEVEL_ID, ReactionType.LIKE, REACTION_TIME);

            Assertions.assertNotEquals(a.hashCode(), b.hashCode());
        }
    }
}