package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.*;
import org.springframework.data.annotation.PersistenceCreator;

public class ObjectLayer {

    private Map<Position, PlacedObject> objects;


    /* CONSTRUCTORS (or CREATORS) */

    ///
    /// Creates a new empty ObjectLayer.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects assigns 'this.objects' to a new empty hash map.
    ///
    @PersistenceCreator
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

    ///
    /// Returns a copy of the object at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects returns a copy of the object stored at `pos`.
    /// @param pos the position of the object to retrieve.
    /// @return a copy of the object stored at `pos`.
    /// @throws NoSuchElementException if no object exists at `pos`.
    ///
    public PlacedObject getObjectAt(final Position pos) {
        for (Map.Entry<Position, PlacedObject> entry : this.objects.entrySet()) {
            if (entry.getKey().equals(pos)) {
                return new PlacedObject(entry.getValue());
            }
        }
        throw new NoSuchElementException("Object " + pos + " does not exist.");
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