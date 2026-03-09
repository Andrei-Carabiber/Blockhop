package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the ObjectLayer class")
public class ObjectLayerTest {

    @Test
    @DisplayName("method ObjectLayer() should work as expected")
    public void testBasicObjectLayer() {
        ObjectLayer objectLayer = new ObjectLayer();

        assertNotNull(objectLayer);
        assertTrue(objectLayer.getObjects().isEmpty());
    }

    public static Stream<Arguments> objectLayerMapTestProvider() {
        return Stream.of(
                Arguments.of(new Position(0,0),
                        new Position(1,0),
                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new PlacedObject(ObjectType.COIN_BRONZE, ObjectType.COIN_GOLD)),
                Arguments.of(new Position(1,1),
                        new Position(2,0),
                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)),
                Arguments.of(new Position(1,1),
                        new Position(0,0),
                        new PlacedObject(ObjectType.COIN_BRONZE, ObjectType.COIN_GOLD),
                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER))
                        );
    }

    @ParameterizedTest(name = "the map should contain the two pairs: " +
            "<position = {0}, placedObject = {2}> and <position2 = {1}, placedObject2 = {3}>")
    @MethodSource("objectLayerMapTestProvider")
    public void testBasicObjectLayerMap(Position position, Position position2, PlacedObject placedObject, PlacedObject placedObject2) {

        Map<Position, PlacedObject> objects = new HashMap<>();
        objects.put(position, placedObject);
        objects.put(position2, placedObject2);

        ObjectLayer objectLayer = new ObjectLayer(objects);

        assertNotNull(objectLayer);
        assertFalse(objectLayer.getObjects().isEmpty());
        assertEquals(objects, objectLayer.getObjects());
        assertEquals(placedObject, objectLayer.getObjects().get(position));
        assertEquals(placedObject2, objectLayer.getObjects().get(position2));
    }


}