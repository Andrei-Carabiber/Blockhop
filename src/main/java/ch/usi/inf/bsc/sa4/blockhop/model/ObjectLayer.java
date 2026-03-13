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
            // TODO: change new Position with copy constructor (when implemented).
            Position key = new Position(entry.getKey().getX(), entry.getKey().getY());
            // TODO: change new PlacedObject with copy constructor (when implemented).
            PlacedObject value = new PlacedObject(entry.getValue().getType(), entry.getValue().getContent());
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
            // TODO: change new Position with copy constructor (when implemented).
            Position key = new Position(entry.getKey().getX(), entry.getKey().getY());
            // TODO: change new PlacedObject with copy constructor (when implemented).
            PlacedObject value = new PlacedObject(entry.getValue().getType(), entry.getValue().getContent());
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
            // TODO: change new Position with copy constructor (when implemented).
            Position position = new Position(entry.getKey().getX(), entry.getKey().getY());
            // TODO: change new PlacedObject with copy constructor (when implemented).
            PlacedObject placedObject = new PlacedObject(entry.getValue().getType(), entry.getValue().getContent());
            copy.put(position, placedObject);
        }
        return copy;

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

        if (!this.objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist");
        }

        PlacedObject placedObject = this.objects.get(pos);
        // TODO: change new PlacedObject with copy constructor (when implemented).
        PlacedObject copy = new PlacedObject(placedObject.getType(), placedObject.getContent());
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
    /// @throws IllegalArgumentException if an object already exists at the given position.
    ///
    public void addObject(final Position pos, final PlacedObject object) {
        if (this.objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " already exists");
        }

        // TODO: change new Position with copy constructor (when implemented).
       Position position = new Position(pos.getX(), pos.getY());
        // TODO: change new PlacedObject with copy constructor (when implemented).
       PlacedObject placedObject = new PlacedObject(object.getType(), object.getContent());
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

}