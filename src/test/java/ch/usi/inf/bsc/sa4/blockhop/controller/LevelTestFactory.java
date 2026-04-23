package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

import java.util.HashMap;
import java.util.Map;

///
/// Factory class for creating test Level instances.
/// Centralizes object construction to reduce coupling in test classes.
///
public final class LevelTestFactory {

    /// Default clear condition used across all factory methods.
    private static final ClearCondition DEFAULT_CLEAR_CONDITION =
            new ClearCondition(ClearConditionType.COLLECT_COINS, 5);

    ///
    /// Private constructor to prevent instantiation.
    ///
    private LevelTestFactory() {}

    ///
    /// Creates a simple Level with no objects and a COLLECT_COINS clear condition.
    ///
    /// @param creatorId the creator switch ID
    /// @return a simple Level instance
    ///
    public static Level simpleLevel(final String creatorId) {
        return new Level("Test Level", creatorId, "description",
                new WorldLayer(), new ObjectLayer(), DEFAULT_CLEAR_CONDITION);
    }

    ///
    /// Creates a Level with one BOX+COIN_GOLD object at position (1,2).
    ///
    /// @param creatorId the creator switch ID
    /// @return a Level instance with one placed object
    ///
    public static Level levelWithBoxAndCoin(final String creatorId) {
        final Map<Position, PlacedObject> objects = new HashMap<>();
        objects.put(new Position(1, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD));
        return new Level("Test Level", creatorId, "description",
                new WorldLayer(), new ObjectLayer(objects), DEFAULT_CLEAR_CONDITION);
    }

    ///
    /// Returns the expected clear condition type string.
    ///
    /// @return the string representation of COLLECT_COINS
    ///
    public static String expectedClearConditionType() {
        return ClearConditionType.COLLECT_COINS.toString();
    }

    ///
    /// Returns the expected object type.
    ///
    /// @return ObjectType.BOX
    ///
    public static ObjectType expectedObjectType() {
        return ObjectType.BOX;
    }

    ///
    /// Returns the expected object content.
    ///
    /// @return ObjectType.COIN_GOLD
    ///
    public static ObjectType expectedObjectContent() {
        return ObjectType.COIN_GOLD;
    }
}