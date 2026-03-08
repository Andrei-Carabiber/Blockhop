package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.*;

public class ObjectLayer {

    private Map<Position, PlacedObject> objects;


    /* CONSTRUCTORS (or CREATORS) */

    ///
    /// Creates a new empty object layer.
    /// @spec.requires nothing.
    ///
    public ObjectLayer() {

        this.objects = new HashMap<>();
    }

    ///
    /// Creates a new object layer with the given objects Map.
    /// @spec.requires nothing.
    /// @param objects A map containing the object layer data.
    /// @throws IllegalArgumentException if 'objects == null' or if
    /// objects contains null keys or values.
    ///
    public ObjectLayer(Map<Position, PlacedObject> objects) {
        if (objects == null) {
            throw new IllegalArgumentException("objects cannot be null");
        }

        this.objects = new HashMap<>();

        for (Map.Entry<Position, PlacedObject> entry : objects.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                throw new IllegalArgumentException("object contains null values");
            }
            this.objects.put(entry.getKey(), entry.getValue());
        }
    }


    /* GETTERS (or OBSERVERS) */

    ///
    /// Returns an unmodifiable copy of 'objects' map.
    /// @spec.requires nothing.
    /// @return a Map that contains the same Position and PlacedObject objects of 'objects'.
    ///
    public Map<Position, PlacedObject> getObjects() {

        return Collections.unmodifiableMap(this.objects);
    }

    ///
    /// Returns the PlacedObject at the given position.
    /// @spec.requires nothing.
    /// @return an Optional<PlacedObject>.
    /// @throws IllegalArgumentException if 'pos == null'
    ///
    public Optional<PlacedObject> getObject(final Position pos) {
        if (pos == null) {
            throw new IllegalArgumentException("pos cannot be null");
        }

        return Optional.ofNullable(this.objects.get(pos));
    }

}