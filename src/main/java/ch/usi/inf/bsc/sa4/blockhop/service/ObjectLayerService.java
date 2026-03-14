package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;

import java.util.Map;

public class ObjectLayerService {

    private static final int MAP_WIDTH = 256;
    private static final int MAP_HEIGHT = 14;

    public boolean validateCoordinates(final Position pos) {
        return pos.getX() >= 0 && pos.getX() < MAP_WIDTH
            && pos.getY() >= 0 && pos.getY() < MAP_HEIGHT;
    }

    public boolean existsObjectAt(final ObjectLayer objectLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        return objectLayer.getObjects().containsKey(pos);
    }

    public PlacedObject getObjectAt(final ObjectLayer objectLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (!objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
        }

        return objects.get(pos);
    }

    public ObjectLayer addObject(final ObjectLayer objectLayer, final Position pos, final PlacedObject object) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        objects.put(new Position(pos), new PlacedObject(object));
        return new ObjectLayer(objects);
    }

    public ObjectLayer removeObject(final ObjectLayer objectLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (!objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
        }

        objects.remove(pos);
        return new ObjectLayer(objects);
    }

    public ObjectLayer updateObjectProperty(final ObjectLayer objectLayer, final Position pos, final ObjectType content) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (!objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
        }

        PlacedObject currentObject = objects.get(pos);
        PlacedObject updatedObject = new PlacedObject(currentObject.getType(), content);

        objects.put(new Position(pos), updatedObject);
        return new ObjectLayer(objects);
    }
}