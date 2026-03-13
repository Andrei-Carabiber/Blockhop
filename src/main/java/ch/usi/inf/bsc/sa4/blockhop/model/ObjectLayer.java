package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ObjectLayer {

    private Map<Position, PlacedObject> objects;

    /* CONSTRUCTORS (or CREATORS) */

    /// Creates a new empty object layer.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects assigns 'this.objects' to a new empty hash map.
    ///
    public ObjectLayer() {

        this.objects = new HashMap<>();
    }

    /// Copy constructor for ObjectLayer
    /// 
    /// @spec.requires other to be not null
    /// @spec.effects creates a new ObjectLayer with the same content of the provided
    ///               ObjectLayer if other is null, creates an empty ObjectLayer
    ///
    public ObjectLayer(ObjectLayer other) {
        this.objects = (other != null)
                ? new HashMap<>(other.objects)
                : new HashMap<>();
    }

    /// Creates a new object layer using the given 'objects' Map.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects assigns 'this.objects' to a new hash map with 'objects' map
    ///               content.
    /// @param objects a Map<Position, PlacedObject> containing the object
    ///                layer data.
    ///
    public ObjectLayer(Map<Position, PlacedObject> objects) {

        this.objects = new HashMap<>(objects);
    }

    /* GETTERS (or OBSERVERS) */

    /// Returns an unmodifiable copy of 'objects' Map.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @return a Map that contains the same Position and PlacedObject objects
    ///         of 'objects'.
    ///
    public Map<Position, PlacedObject> getObjects() {

        return Collections.unmodifiableMap(this.objects);
    }

    /// Returns the PlacedObject at the given position.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @param pos a Position object.
    /// @return a PlacedObject.
    /// @throws IllegalArgumentException if no keys are mapped with the given pos.
    ///
    public PlacedObject getObject(final Position pos) {

        if (!this.objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist");
        }

        return this.objects.get(pos);
    }

    /* SETTERS (or MUTATORS) */

    /// Change the current 'objects' Map to the new one.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects modifies 'this.objects' using the given Map 'objects'.
    /// @param objects a Map.
    ///
    public void setObjects(Map<Position, PlacedObject> objects) {
        this.objects = new HashMap<>(objects);
    }

    /* OVERRIDDEN METHODS */

    /// Returns a string representation of 'this' objects.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @return a String containing the ObjectLayer and its contents.
    ///
    @Override
    public String toString() {
        return "ObjectLayer{objects=" + objects + "}";
    }

    /// Checks if two objects are equal.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @param o an Object that has to be compared with the 'this' instance.
    /// @return a boolean. 'true' if the objects are equal and 'false' if they
    ///         are different.
    ///
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (getClass() != o.getClass())
            return false;

        ObjectLayer that = (ObjectLayer) o;
        return Objects.equals(objects, that.objects);
    }

    /// Returns the hash code of 'this' ObjectLayer.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @return the hash code representation of the Object.
    ///
    @Override
    public int hashCode() {
        return Objects.hash(objects);
    }

}