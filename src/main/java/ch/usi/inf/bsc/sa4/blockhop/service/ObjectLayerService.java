package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerBatchOperationDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

///
/// Service for managing and manipulating object layers in levels.
/// Provides functionality to add, remove, and update objects within
/// the game level's object layer, as well as validate coordinates
/// and manage permission checks.
///
@Service
public class ObjectLayerService {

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

    /// Operation name used for adding an object in a batch save.
    private static final String ADD_OPERATION = "add";

    /// Operation name used for removing an object in a batch save.
    private static final String REMOVE_OPERATION = "remove";

    /// Operation name used for updating an object's content in a batch save.
    private static final String UPDATE_PROPERTY_OPERATION = "updateProperty";

    /// Service for managing level-related operations.
    private final LevelService levelService;

    /// Repository for persisting level data.
    private final LevelRepository levelRepository;

    /// Repository for persisting attempt data.
    private final AttemptRepository attemptRepository;

    ///
    /// Constructs an ObjectLayerService with the required dependencies.
    ///
    /// @param levelService the service for managing levels
    /// @param levelRepository the repository for persisting level data
    /// @param attemptRepository the repository for persisting attempt data
    ///
    @Autowired
    public ObjectLayerService(final LevelService levelService,
                              final LevelRepository levelRepository,
                              final AttemptRepository attemptRepository) {
        this.levelService = levelService;
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
    }

    /* VALIDATE COORDINATES */

    /// Checks whether the given position is inside the valid map boundaries.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns `true` if `pos` is within the map boundaries,
    ///     `false` otherwise.
    /// @param pos the position to validate.
    /// @return `true` if `pos` is valid, `false` otherwise.
    public boolean validateCoordinates(final Position pos) {
        return pos.getX() >= 0 && pos.getX() < MAP_WIDTH
                && pos.getY() >= 0 && pos.getY() < MAP_HEIGHT;
    }

    /* EXISTS OBJECT AT */

    /// Checks whether an object exists at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns `true` if `objectLayer` contains an object
    ///     at `pos`, `false` otherwise.
    /// @param objectLayer the object layer to inspect.
    /// @param x the x coordinate to check.
    /// @param y the y coordinate to check.
    /// @return `true` if an object exists at `(x, y)`, `false` otherwise.
    /// @throws IllegalArgumentException if `(x, y)` is outside the map
    ///     boundaries.
    public boolean existsObjectAt(final ObjectLayer objectLayer, final int x, final int y) {
        final Position pos = new Position(x, y);
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }

        return objectLayer.getObjects().containsKey(pos);
    }

    /* GET OBJECT LAYER FROM LEVEL */

    /// Retrieves the object layer of a specific level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @param levelId the id of the level.
    /// @param userId the id of the requesting user.
    /// @throws NoSuchElementException if the level does not exist.
    /// @throws IllegalStateException if the level is published.
    /// @throws SecurityException if the user is not the creator of the level.
    public ObjectLayer getObjectLayerFromLevel(String levelId, String userId) {

        final Level level = levelService.getLevelById(levelId);

        if (level.isPublished()) {
            throw new IllegalStateException("Level " + levelId + " is already published. Cannot modify the object layer.");
        }

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        return level.getObjectLayer();
    }

    /* GET OBJECT AT */

    /// Returns the object stored at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a defensive copy of the object stored at
    ///     `pos` in `objectLayer`.
    /// @param objectLayer the object layer to inspect.
    /// @param x the x coordinate of the object to retrieve.
    /// @param y the y coordinate of the object to retrieve.
    /// @return a copy of the object stored at position `(x, y)`.
    /// @throws IllegalArgumentException if `(x, y)` is outside the map
    ///     boundaries.
    /// @throws NoSuchElementException if no object exists at `(x, y)`.
    public PlacedObject getObjectAt(final ObjectLayer objectLayer, final int x, final int y) {
        final Position pos = new Position(x, y);
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }

        if (!objectLayer.getObjects().containsKey(pos)) {
            throw new NoSuchElementException(OBJECT_NOT_FOUND + pos + " does not exist.");
        }

        return objectLayer.getObjectAt(pos);
    }

    /* GET OBJECT AT FOR LEVEL */

    /// Retrieves the object at the given position in the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects returns a defensive copy of the object at `(x, y)`
    ///     in the object layer of the level identified by `levelId`.
    /// @param levelId the id of the level.
    /// @param x the x coordinate of the object to retrieve.
    /// @param y the y coordinate of the object to retrieve.
    /// @return a copy of the object at `(x, y)` in the given level.
    /// @throws NoSuchElementException if the level or object does not exist.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds.
    public PlacedObject getObjectAtForLevel(final String levelId, final int x, final int y) {
        final Level level = levelService.getLevelById(levelId);
        return getObjectAt(level.getObjectLayer(), x, y);
    }

    /* ADD OBJECT */
    /// Returns a new object layer with a new object added at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects returns a new `ObjectLayer` like `objectLayer` but
    ///     also containing `object` at `pos`.
    /// @param objectLayer the original object layer.
    /// @param x the x coordinate where the object must be added.
    /// @param y the y coordinate where the object must be added.
    /// @param object the object to add.
    /// @return a new object layer containing the added object.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds.
    /// @throws IllegalStateException if an object already exists at `(x, y)`.
    public ObjectLayer addObject(final ObjectLayer objectLayer, final int x, final int y, final PlacedObject object) {
        final Position pos = new Position(x, y);
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }

        final Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (objects.containsKey(pos)) {
            throw new IllegalStateException(OBJECT_NOT_FOUND + pos + " already exists.");
        }

        objects.put(new Position(pos), new PlacedObject(object));
        return new ObjectLayer(objects);
    }

    /* ADD OBJECT TO LEVEL */
    /// Adds a placed object to a level's object layer.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects adds a new `PlacedObject` at `(x, y)` and saves the level.
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @param x the x coordinate where to place the object.
    /// @param y the y coordinate where to place the object.
    /// @param type the ObjectType of the PlacedObject to be placed.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds.
    /// @throws SecurityException if the user is not the creator of the level.
    /// @throws IllegalStateException if the level is published or an object
    ///     already exists at `(x, y)`.
    public ObjectLayer addObjectToLevel(String levelId, String userId, int x, int y, ObjectType type) {
        final Level level = checkAndGetLevel(levelId, userId);
        final PlacedObject placedObject = new PlacedObject(type, ObjectType.NONE);
        final ObjectLayer updatedObjectLayer = addObject(level.getObjectLayer(), x, y, placedObject);
        level.setObjectLayer(updatedObjectLayer);

        // Delete all creator attempts when level is modified - they are no longer valid
        attemptRepository.deleteByUserIdAndLevelId(userId, levelId);

        levelService.needsRecompletionBeforePublish(level, userId);

        levelRepository.save(level);

        return updatedObjectLayer;
    }

    /* REMOVE OBJECT */

    /// Returns a new object layer without the object at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects returns a new `ObjectLayer` like `objectLayer` but
    ///     without the object at `pos`.
    /// @param objectLayer the original object layer.
    /// @param x the x coordinate of the object to remove.
    /// @param y the y coordinate of the object to remove.
    /// @return a new object layer without the object at `(x, y)`.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds.
    /// @throws NoSuchElementException if no object exists at `(x, y)`.
    public ObjectLayer removeObject(final ObjectLayer objectLayer, final int x, final int y) {
        final Position pos = new Position(x, y);
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }

        final Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (!objects.containsKey(pos)) {
            throw new NoSuchElementException(OBJECT_NOT_FOUND + pos + " does not exist.");
        }

        objects.remove(pos);
        return new ObjectLayer(objects);
    }

    /* REMOVE OBJECT FROM LEVEL */

    /// Removes a placed object from a level's object layer.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects removes the `PlacedObject` at `(x, y)` and saves the level.
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @param x the x coordinate of the placed object.
    /// @param y the y coordinate of the placed object.
    /// @return the object layer with the removed object.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds.
    /// @throws SecurityException if the user is not the creator of the level.
    /// @throws IllegalStateException if the level is already published.
    /// @throws NoSuchElementException if no object exists at `(x, y)`.
    public ObjectLayer removeObjectFromLevel(String levelId, String userId, int x, int y) {
        final Level level = checkAndGetLevel(levelId, userId);
        final ObjectLayer updatedObjectLayer = removeObject(level.getObjectLayer(), x, y);
        level.setObjectLayer(updatedObjectLayer);

        // Delete all creator attempts when level is modified - they are no longer valid
        attemptRepository.deleteByUserIdAndLevelId(userId, levelId);
        levelService.needsRecompletionBeforePublish(level, userId);

        levelRepository.save(level);

        return updatedObjectLayer;
    }

    ///
    /// Applies several object layer operations to a level with one save.
    ///
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @param operations the ordered object layer operations to apply.
    /// @return the updated object layer.
    /// @throws IllegalArgumentException if an operation, position, or object
    ///     type is invalid.
    /// @throws NoSuchElementException if the level or a target object does not exist.
    /// @throws IllegalStateException if the level is already published.
    /// @throws SecurityException if the user is not the creator of the level.
    ///
    public ObjectLayer applyObjectLayerBatchForLevel(final String levelId,
                                                     final String userId,
                                                     @Nullable final List<ObjectLayerBatchOperationDto> operations) {
        final Level level = checkAndGetLevel(levelId, userId);

        ObjectLayer updatedObjectLayer = level.getObjectLayer();
        if (operations != null && !operations.isEmpty()) {
            for (final ObjectLayerBatchOperationDto operation : operations) {
                updatedObjectLayer = applyObjectLayerOperation(updatedObjectLayer, operation);
            }

            level.setObjectLayer(updatedObjectLayer);
            attemptRepository.deleteByUserIdAndLevelId(userId, levelId);
            levelService.needsRecompletionBeforePublish(level, userId);
            levelRepository.save(level);
        }

        return updatedObjectLayer;
    }

    /* HELPER FUNCTION - CHECK AND GET LEVEL */

    /// Retrieves the level from the database and checks basic conditions.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @return the level corresponding to the given level ID.
    /// @throws IllegalStateException if the level is already published.
    /// @throws SecurityException if the user is not the creator of the
    ///     level.
    private Level checkAndGetLevel(String levelId, String userId) {
        final Level level = levelService.getLevelById(levelId);

        if (level.isPublished()) {
            throw new IllegalStateException("Level " + levelId + " is already published. Cannot modify the object layer.");
        }

        final String creatorSwitchId = level.getCreatorSwitchId();
        if (!userId.equals(creatorSwitchId)) {
            throw new SecurityException("User '" + userId + "' is not the creator of the level.");
        }

        return level;
    }

    private ObjectLayer applyObjectLayerOperation(final ObjectLayer objectLayer,
                                                  final ObjectLayerBatchOperationDto operation) {
        if (operation == null || operation.type() == null) {
            throw new IllegalArgumentException("Object layer operation type is required");
        }

        final ObjectLayer updatedObjectLayer;
        if (ADD_OPERATION.equals(operation.type())) {
            updatedObjectLayer = addBatchObject(objectLayer, operation);
        } else if (REMOVE_OPERATION.equals(operation.type())) {
            updatedObjectLayer = removeObject(objectLayer, operation.x(), operation.y());
        } else if (UPDATE_PROPERTY_OPERATION.equals(operation.type())) {
            updatedObjectLayer = updateObjectProperty(
                    objectLayer,
                    operation.x(),
                    operation.y(),
                    parseBatchContent(operation.newContent()));
        } else {
            throw new IllegalArgumentException("Unsupported object layer operation: " + operation.type());
        }

        return updatedObjectLayer;
    }

    private ObjectLayer addBatchObject(final ObjectLayer objectLayer,
                                       final ObjectLayerBatchOperationDto operation) {
        if (operation.objectType() == null) {
            throw new IllegalArgumentException("Object type is required");
        }

        final PlacedObject placedObject = new PlacedObject(operation.objectType(), ObjectType.NONE);
        return addObject(objectLayer, operation.x(), operation.y(), placedObject);
    }

    private static ObjectType parseBatchContent(@Nullable final String newContent) {
        if (newContent == null) {
            throw new IllegalArgumentException("Object content is required");
        }

        try {
            return ObjectType.valueOf(newContent);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid object content: " + newContent, e);
        }
    }

    /* UPDATE OBJECT PROPERTY */

    /// Returns a new object layer with the object at the given position updated.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects returns a new `ObjectLayer` like `objectLayer` but with
    ///     the object at `pos` having updated content `content`.
    /// @param objectLayer the original object layer.
    /// @param x the x coordinate of the object to update.
    /// @param y the y coordinate of the object to update.
    /// @param content the new content of the object.
    /// @return a new object layer containing the updated object.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds.
    /// @throws NoSuchElementException if no object exists at `(x, y)`.
    public ObjectLayer updateObjectProperty(final ObjectLayer objectLayer, final int x, final int y, final ObjectType content) {
        final Position pos = new Position(x, y);
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }

        if (!objectLayer.getObjects().containsKey(pos)) {
            throw new NoSuchElementException(OBJECT_NOT_FOUND + pos + " does not exist.");
        }

        PlacedObject currentObject = objectLayer.getObjectAt(pos);
        PlacedObject updatedObject = new PlacedObject(currentObject.getType(), content);

        final Map<Position, PlacedObject> objects = objectLayer.getObjects();
        objects.put(new Position(pos), updatedObject);
        return new ObjectLayer(objects);
    }

    /* UPDATE OBJECT PROPERTY FOR LEVEL */
    /// Updates the property of an object in a specific level.
    /// @spec.requires nothing.
    /// @spec.modifies the level identified by `levelId`.
    /// @spec.effects updates the object property at `(x, y)`, saves the level.
    /// @param levelId the id of the level to update.
    /// @param userId the id of the user requesting the update.
    /// @param x the x coordinate of the object to update.
    /// @param y the y coordinate of the object to update.
    /// @param newContent the new content as a string (valid ObjectType name).
    /// @return the updated placed object.
    /// @throws IllegalArgumentException if `(x, y)` is out of bounds or
    ///     `newContent` is not a valid ObjectType name.
    /// @throws NoSuchElementException if the level or object does not exist.
    /// @throws IllegalStateException if the level is already published.
    /// @throws SecurityException if the user is not the creator of the level.
    public PlacedObject updateObjectPropertyForLevel(final String levelId, final String userId,
                                                     final int x, final int y, final String newContent) {
        ObjectType content;
        try {
            content = ObjectType.valueOf(newContent);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid object content: " + newContent, e);
        }

        final Level level = checkAndGetLevel(levelId, userId);
        final ObjectLayer updatedLayer = updateObjectProperty(level.getObjectLayer(), x, y, content);
        level.setObjectLayer(updatedLayer);

        // Delete all creator attempts when level is modified - they are no longer valid
        attemptRepository.deleteByUserIdAndLevelId(userId, levelId);
        levelService.needsRecompletionBeforePublish(level, userId);

        levelRepository.save(level);

        final Position position = new Position(x, y);
        return updatedLayer.getObjectAt(position);
    }
}
