package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.NoSuchElementException;

/// Tests for pure object layer operations.
@DisplayName("ObjectLayerOperations")
/* default */ class ObjectLayerOperationsTest {

    /// Existing object position used by these tests.
    private static final Position OBJECT_POSITION = new Position(1, 1);

    /// Existing object layer used by these tests.
    private static final ObjectLayer OBJECT_LAYER = new ObjectLayer(Map.of(
            OBJECT_POSITION,
            new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));

    @Test
    @DisplayName("validateCoordinates accepts in-bounds positions and rejects out-of-bounds positions")
    /* default */ void validateCoordinatesChecksBounds() {
        Assertions.assertAll(
                () -> Assertions.assertTrue(ObjectLayerOperations.validateCoordinates(new Position(0, 0))),
                () -> Assertions.assertTrue(ObjectLayerOperations.validateCoordinates(new Position(255, 13))),
                () -> Assertions.assertFalse(ObjectLayerOperations.validateCoordinates(new Position(256, 0))),
                () -> Assertions.assertFalse(ObjectLayerOperations.validateCoordinates(new Position(0, 14))));
    }

    @Test
    @DisplayName("existsObjectAt reports whether an object is present")
    /* default */ void existsObjectAtReportsPresence() {
        Assertions.assertAll(
                () -> Assertions.assertTrue(ObjectLayerOperations.existsObjectAt(OBJECT_LAYER, 1, 1)),
                () -> Assertions.assertFalse(ObjectLayerOperations.existsObjectAt(OBJECT_LAYER, 2, 2)));
    }

    @Test
    @DisplayName("getObjectAt returns the requested object or throws when missing")
    /* default */ void getObjectAtReturnsObjectOrThrows() {
        final PlacedObject object = ObjectLayerOperations.getObjectAt(OBJECT_LAYER, 1, 1);

        Assertions.assertAll(
                () -> Assertions.assertEquals(ObjectType.BOX, object.getType()),
                () -> Assertions.assertThrows(
                        NoSuchElementException.class,
                        () -> ObjectLayerOperations.getObjectAt(OBJECT_LAYER, 2, 2)));
    }

    @Test
    @DisplayName("addObject adds the object and rejects occupied positions")
    /* default */ void addObjectAddsObjectAndRejectsOccupiedPosition() {
        final PlacedObject object = new PlacedObject(ObjectType.COIN_GOLD, ObjectType.NONE);
        final ObjectLayer updated = ObjectLayerOperations.addObject(new ObjectLayer(), 2, 2, object);

        Assertions.assertAll(
                () -> Assertions.assertEquals(ObjectType.COIN_GOLD, updated.getObjectAt(new Position(2, 2)).getType()),
                () -> Assertions.assertThrows(
                        IllegalStateException.class,
                        () -> ObjectLayerOperations.addObject(OBJECT_LAYER, 1, 1, object)));
    }

    @Test
    @DisplayName("removeObject removes existing objects and rejects missing ones")
    /* default */ void removeObjectRemovesExistingObject() {
        final ObjectLayer updated = ObjectLayerOperations.removeObject(OBJECT_LAYER, 1, 1);

        Assertions.assertAll(
                () -> Assertions.assertFalse(updated.getObjects().containsKey(OBJECT_POSITION)),
                () -> Assertions.assertThrows(
                        NoSuchElementException.class,
                        () -> ObjectLayerOperations.removeObject(OBJECT_LAYER, 2, 2)));
    }

    @Test
    @DisplayName("updateObjectProperty changes content and rejects missing objects")
    /* default */ void updateObjectPropertyChangesContent() {
        final ObjectLayer updated = ObjectLayerOperations.updateObjectProperty(
                OBJECT_LAYER,
                1,
                1,
                ObjectType.COIN_GOLD);

        Assertions.assertAll(
                () -> Assertions.assertEquals(ObjectType.COIN_GOLD, updated.getObjectAt(OBJECT_POSITION).getContent()),
                () -> Assertions.assertThrows(
                        NoSuchElementException.class,
                        () -> ObjectLayerOperations.updateObjectProperty(OBJECT_LAYER, 2, 2, ObjectType.COIN_GOLD)));
    }

    @Test
    @DisplayName("parseObjectContent converts valid values and rejects invalid content")
    /* default */ void parseObjectContentConvertsValidValues() {
        Assertions.assertAll(
                () -> Assertions.assertEquals(
                        ObjectType.COIN_GOLD,
                        ObjectLayerOperations.parseObjectContent("COIN_GOLD")),
                () -> Assertions.assertThrows(
                        IllegalArgumentException.class,
                        () -> ObjectLayerOperations.parseObjectContent(null)),
                () -> Assertions.assertThrows(
                        IllegalArgumentException.class,
                        () -> ObjectLayerOperations.parseObjectContent("not-an-object")));
    }
}
