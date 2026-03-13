package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.*;

public class ObjectLayer {

    private Map<Position, PlacedObject> objects;


    /* CONSTRUCTORS (or CREATORS) */

    ///
    /// Creates a new empty ObjectLayer.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects assigns 'this.objects' to a new empty hash map.
    ///
    public ObjectLayer() {

        this.objects = new HashMap<>();
    }

    ///
    /// Creates a new ObjectLayer by copying the given 'other' ObjectLayer.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects initializes this object with a deep copy of 'other'.
    /// @param other the ObjectLayer to copy.
    ///
    public ObjectLayer(ObjectLayer other) {
        Map<Position, PlacedObject> copy = new HashMap<>();
        for (Map.Entry<Position, PlacedObject> entry : other.objects.entrySet()) {
            Position key = new Position(entry.getKey());
            PlacedObject value = new PlacedObject(entry.getValue());
            copy.put(key, value);
        }
        this.objects = copy;
    }

    ///
    /// Creates a new object layer using the given 'objects' Map.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects assigns 'this.objects' to a new hash map with 'objects' map content.
    /// @param objects a Map<Position, PlacedObject> containing the object layer data.
    ///
    public ObjectLayer(Map<Position, PlacedObject> objects) {
        Map<Position, PlacedObject> copy = new HashMap<>();
        for (Map.Entry<Position, PlacedObject> entry : objects.entrySet()) {
            Position key = new Position(entry.getKey());

            if (!validateCoordinates(key)) {
                throw new IllegalArgumentException("Position " + key + " is outside the map boundaries.");
            }

            PlacedObject value = new PlacedObject(entry.getValue());
            copy.put(key, value);
        }

        this.objects = copy;
    }


    /* GETTERS (or OBSERVERS) */

    ///
    /// Returns a copy of 'objects' Map.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @return a Map that contains the same Position and PlacedObject objects of 'objects'.
    ///
    public Map<Position, PlacedObject> getObjects() {

        Map<Position, PlacedObject> copy = new HashMap<>();
        for (Map.Entry<Position, PlacedObject> entry : this.objects.entrySet()) {
            Position position = new Position(entry.getKey());
            PlacedObject placedObject = new PlacedObject(entry.getValue());
            copy.put(position, placedObject);
        }
        return copy;

    }

    /// Checks whether an object already exists at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns `true` if this object layer contains an object at `pos`, `false` otherwise.
    /// @param pos a Position object.
    /// @return `true` if an object exists at `pos`, `false` otherwise.
    public boolean existsObjectAt(final Position pos){
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        return this.objects.containsKey(pos);
    }

    ///
    /// Returns the PlacedObject at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @param pos a Position object.
    /// @return a PlacedObject.
    /// @throws IllegalArgumentException if no keys are mapped
    /// with the given pos.
    ///
    public PlacedObject getObjectAt(final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if (!this.objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist");
        }

        PlacedObject placedObject = this.objects.get(pos);
        PlacedObject copy = new PlacedObject(placedObject);
        return copy;
    }


    /* SETTERS (or MUTATORS) */

    ///
    /// Adds a new object to this 'objects'.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects modifies 'objects' inserting a new <key, value> pair.
    /// @param pos a Position object.
    /// @param object A PlacedObject object.
    /// @throws IllegalArgumentException if an object already exists at the given position
    /// or the given position is invalid.
    ///
    public void addObject(final Position pos, final PlacedObject object) {
        if (this.objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " already exists");
        }

        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

       Position position = new Position(pos);
       PlacedObject placedObject = new PlacedObject(object);

        this.objects.put(position, placedObject);
    }

    ///
    /// Removes a <Position, Object> map using the given pos.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects modifies 'objects' removing the key assigned to the given pos.
    /// @param pos a Position object.
    /// @throws IllegalArgumentException if no objects are mapped with the given pos.
    ///
    public void removeObject(final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if (!this.objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist");
        }

        this.objects.remove(pos);
    }


    /* OVERRIDDEN METHODS */

    ///
    /// Returns a string representation of 'this' objects.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @return a String containing the ObjectLayer and its contents.
    ///
    @Override
    public String toString() {
        return "ObjectLayer{objects=" + objects + "}";
    }

    ///
    /// Checks if two objects are equal.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @param o an Object that has to be compared with the 'this' instance.
    /// @return a boolean. 'true' if the objects are equal and 'false' if
    /// they are different.
    ///
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ObjectLayer)) return false;

        ObjectLayer that = (ObjectLayer) o;
        return Objects.equals(objects, that.objects);
    }

    ///
    /// Returns the hash code of 'this' ObjectLayer.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @return the hash code representation of the Object.
    ///
    @Override
    public int hashCode() {
        return Objects.hash(objects);
    }

    /* UPDATE OBJECT PROPERTY */

    /// Updates the properties of an existing object.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects Replaces the object mapped at `pos` with a new `PlacedObject` having the same type and the given `content`.
    /// @param pos a Position object.
    /// @param content the new content of the object.
    /// @throws IllegalArgumentException if no object exists at `pos` or if the new content is invalid for the object type.
    public void updateObjectProperty(final Position pos, final ObjectType content){
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if(!this.objects.containsKey(pos)){
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
        }

        PlacedObject currentObject = this.objects.get(pos);
        PlacedObject updatedObject = new PlacedObject(currentObject.getType(), content);

        this.objects.put(new Position(pos), updatedObject);
    }

    /* VALIDATE COORDINATES */

    private static final int MAP_WIDTH = 256;
    private static final int MAP_HEIGHT = 14;

    /// Verifies that the object position is within valid map boundaries.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns `true` if `pos` is within the valid map boundaries, `false` otherwise.
    /// @param pos a Position object.
    /// @return `true` if `pos` is valid, `false` otherwise.
    public boolean validateCoordinates(final Position pos){
        return pos.getX() >= 0 && pos.getX() < MAP_WIDTH
            && pos.getY() >= 0 && pos.getY() < MAP_HEIGHT;
    }
}