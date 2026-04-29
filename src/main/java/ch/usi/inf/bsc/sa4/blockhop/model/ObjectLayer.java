package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.data.annotation.PersistenceCreator;

///
/// Represents the object layer of a level,
/// containing placed objects at specific positions.
///
public class ObjectLayer {

    /// The map of positions to placed objects in this layer.
    private final Map<Position, PlacedObject> objects;


    /* CONSTRUCTORS */

    ///
    /// Creates a new empty ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects assigns this.objects to a new empty map
    ///
    @PersistenceCreator
    public ObjectLayer() {
        this.objects = new ConcurrentHashMap<>();
    }

    ///
    /// Creates a new ObjectLayer by copying the given other ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects initializes this object with a deep copy of other
    /// @param other the ObjectLayer to copy
    ///
    public ObjectLayer(final ObjectLayer other) {
        this.objects = other.objects.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> new Position(e.getKey()),
                        e -> new PlacedObject(e.getValue()),
                        (a, b) -> b,
                        ConcurrentHashMap::new
                ));
    }

    ///
    /// Creates a new object layer using the given objects Map.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects assigns this.objects to a new map with the given content
    /// @param objects a Map containing the object layer data
    ///
    public ObjectLayer(final Map<Position, PlacedObject> objects) {
        this.objects = objects.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> new Position(e.getKey()),
                        e -> new PlacedObject(e.getValue()),
                        (a, b) -> b,
                        ConcurrentHashMap::new
                ));
    }


    /* OBSERVERS */

    ///
    /// Returns a deep copy of the objects Map.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a Map with copies of all entries
    /// @return a deep copy of the objects map
    ///
    public Map<Position, PlacedObject> getObjects() {
        return this.objects.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> new Position(e.getKey()),
                        e -> new PlacedObject(e.getValue()),
                        (a, b) -> b,
                        ConcurrentHashMap::new
                ));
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
        return this.objects.entrySet().stream()
                .filter(e -> e.getKey().equals(pos))
                .map(e -> new PlacedObject(e.getValue()))
                .findFirst()
                .orElseThrow(() ->
                        new NoSuchElementException("Object " + pos + " does not exist."));
    }


    /* OVERRIDDEN METHODS */

    ///
    /// Returns a string representation of this ObjectLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String with the ObjectLayer contents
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
    public boolean equals(final Object o) {
        return this == o || (o instanceof ObjectLayer that && Objects.equals(objects, that.objects));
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