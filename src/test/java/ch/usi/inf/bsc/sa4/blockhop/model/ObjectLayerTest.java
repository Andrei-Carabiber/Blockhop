package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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

    /*
    @Test
    @DisplayName("method ObjectLayer(Map<Position, PlacedObject>) should work as expected")
    public void testBasicObjectLayerMap() {
        Map<Position, PlacedObject> objects = new HashMap<>();
        ObjectLayer objectLayer = new ObjectLayer(objects);
        assertNotNull(objectLayer);
        assertFalse(objectLayer.getObjects().isEmpty());
    }
     */
}