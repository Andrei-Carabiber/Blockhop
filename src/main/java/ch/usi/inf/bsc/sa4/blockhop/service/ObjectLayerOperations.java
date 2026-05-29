/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.NoSuchElementException;

/// Pure operations for object layer manipulation.
/* default */ final class ObjectLayerOperations {

    /// The width of the game map in tiles.
    private static final int MAP_WIDTH = 256;

    /// The height of the game map in tiles.
    private static final int MAP_HEIGHT = 14;

    /// Error message prefix for out-of-bounds position.
    private static final String POSITION_OUT_OF_BOUNDS = "Position ";

    /// Error message suffix for out-of-bounds position.
    private static final String OUT_OF_BOUNDS_SUFFIX = " is outside the map boundaries.";

    /// Error message prefix for non-existent objects.
    private static final String OBJECT_NOT_FOUND = "Object ";

    private ObjectLayerOperations() {
    }

    /* default */ static boolean validateCoordinates(final Position pos) {
        return pos.getX() >= 0 && pos.getX() < MAP_WIDTH
                && pos.getY() >= 0 && pos.getY() < MAP_HEIGHT;
    }

    /* default */ static boolean existsObjectAt(final ObjectLayer objectLayer, final int x, final int y) {
        final Position pos = new Position(x, y);
        validatePosition(pos);
        return objectLayer.getObjects().containsKey(pos);
    }

    /* default */ static PlacedObject getObjectAt(final ObjectLayer objectLayer, final int x, final int y) {
        final Position pos = new Position(x, y);
        validateExistingObject(objectLayer, pos);
        return objectLayer.getObjectAt(pos);
    }

    /* default */ static ObjectLayer addObject(final ObjectLayer objectLayer, final int x, final int y,
                                               final PlacedObject object) {
        final Position pos = new Position(x, y);
        validatePosition(pos);

        final Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (objects.containsKey(pos)) {
            throw new IllegalStateException(OBJECT_NOT_FOUND + pos + " already exists.");
        }

        objects.put(new Position(pos), new PlacedObject(object));
        return new ObjectLayer(objects);
    }

    /* default */ static ObjectLayer removeObject(final ObjectLayer objectLayer, final int x, final int y) {
        final Position pos = new Position(x, y);
        validateExistingObject(objectLayer, pos);

        final Map<Position, PlacedObject> objects = objectLayer.getObjects();
        objects.remove(pos);
        return new ObjectLayer(objects);
    }

    /* default */ static ObjectLayer updateObjectProperty(final ObjectLayer objectLayer, final int x, final int y,
                                                          final ObjectType content) {
        final Position pos = new Position(x, y);
        validateExistingObject(objectLayer, pos);

        final PlacedObject currentObject = objectLayer.getObjectAt(pos);
        final PlacedObject updatedObject = new PlacedObject(currentObject.getType(), content);
        final Map<Position, PlacedObject> objects = objectLayer.getObjects();
        objects.put(new Position(pos), updatedObject);
        return new ObjectLayer(objects);
    }

    /* default */ static ObjectType parseObjectContent(@Nullable final String newContent) {
        if (newContent == null) {
            throw new IllegalArgumentException("Object content is required");
        }

        try {
            return ObjectType.valueOf(newContent);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid object content: " + newContent, e);
        }
    }

    private static void validateExistingObject(final ObjectLayer objectLayer, final Position pos) {
        validatePosition(pos);
        if (!objectLayer.getObjects().containsKey(pos)) {
            throw new NoSuchElementException(OBJECT_NOT_FOUND + pos + " does not exist.");
        }
    }

    private static void validatePosition(final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }
    }
}
