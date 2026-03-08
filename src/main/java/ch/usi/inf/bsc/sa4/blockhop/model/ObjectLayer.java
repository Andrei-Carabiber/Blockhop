package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.HashMap;
import java.util.Map;

public class ObjectLayer {

    private Map<Position, PlacedObject> objects;

    ///
    /// Creates a new empty object layer.
    ///
    public ObjectLayer() {
        this.objects = new HashMap<>();
    }

    ///
    /// Creates a new object layer with the given objects Map.
    /// @param objects A map containing the object layer data.
    /// @throws IllegalArgumentException if 'objects' == null or if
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
}