package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.data.annotation.PersistenceCreator;

public class ObjectLayer {

    private final Map<Position, PlacedObject> objects;


    /* CONSTRUCTORS */

    ///
    /// Creates a new empty ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects assigns this.objects to a new empty hash map
    ///
    @PersistenceCreator
    public ObjectLayer() {
        this.objects = new HashMap<>();
    }

    ///
    /// Creates a new ObjectLayer by copying the given other ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects initializes this object with a deep copy of other
    /// @param other the ObjectLayer to copy
    ///
    public ObjectLayer(ObjectLayer other) {
        Map<Position, PlacedObject> copy = new HashMap<>(other.objects.size());
        for (Map.Entry<Position, PlacedObject> entry : other.objects.entrySet()) {
            copy.put(new Position(entry.getKey()), new PlacedObject(entry.getValue()));
        }
        this.objects = copy;
    }

    ///
    /// Creates a new object layer using the given objects Map.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects assigns this.objects to a new hash map with the given map content
    /// @param objects a Map containing the object layer data
    ///
    public ObjectLayer(Map<Position, PlacedObject> objects) {
        Map<Position, PlacedObject> copy = new HashMap<>(objects.size());
        for (Map.Entry<Position, PlacedObject> entry : objects.entrySet()) {
            copy.put(new Position(entry.getKey()), new PlacedObject(entry.getValue()));
        }
        this.objects = copy;
    }


    /* OBSERVERS */

    ///
    /// Returns a deep copy of the objects Map.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a Map containing copies of all Position and PlacedObject entries
    /// @return a deep copy of the objects map
    ///
    public Map<Position, PlacedObject> getObjects() {
        Map<Position, PlacedObject> copy = new HashMap<>(this.objects.size());
        for (Map.Entry<Position, PlacedObject> entry : this.objects.entrySet()) {
            copy.put(new Position(entry.getKey()), new PlacedObject(entry.getValue()));
        }
        return copy;
    }

    ///
    /// Returns a copy of the object at the given position.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a copy of the object stored at pos
    /// @param pos the position of the object to retrieve
    /// @return a copy of the object stored at pos
    /// @throws NoSuchElementException if no object exists at pos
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
    /// Returns a string representation of this ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String containing the ObjectLayer and its contents
    /// @return a String containing the ObjectLayer and its contents
    ///
    @Override
    public String toString() {
        return "ObjectLayer{objects=" + objects + "}";
    }

    ///
    /// Checks if two ObjectLayer objects are equal.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the objects are equal, false otherwise
    /// @param o an Object to compare with this instance
    /// @return true if the objects are equal, false otherwise
    ///
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ObjectLayer that)) return false;
        return Objects.equals(objects, that.objects);
    }

    ///
    /// Returns the hash code of this ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the hash code of this ObjectLayer
    /// @return the hash code of this ObjectLayer
    ///
    @Override
    public int hashCode() {
        return Objects.hash(objects);
    }
}