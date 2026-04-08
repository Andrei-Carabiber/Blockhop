package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class ObjectLayerService {

    private static final int MAP_WIDTH = 256;
    private static final int MAP_HEIGHT = 14;

    private final LevelService levelService;
    private final LevelRepository levelRepository;

    @Autowired
    public ObjectLayerService(LevelService levelService, LevelRepository levelRepository) {
        this.levelService = levelService;
        this.levelRepository = levelRepository;
    }

    /* VALIDATE COORDINATES */

    /// Checks whether the given position is inside the valid map boundaries.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns `true` if `pos` is within the map boundaries, `false` otherwise.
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
    /// @spec.effects Returns `true` if `objectLayer` contains an object at `pos`, `false` otherwise.
    /// @param objectLayer the object layer to inspect.
    /// @param pos the position to check.
    /// @return `true` if an object exists at `pos`, `false` otherwise.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries.
    public boolean existsObjectAt(final ObjectLayer objectLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        return objectLayer.getObjects().containsKey(pos);
    }

    /* GET OBJECT LAYER FROM LEVEL */

    ///
    /// Retrieves the object layer of a specific level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @param levelId the id of the level
    /// @param userId  the id of the requesting user
    /// @throws NoSuchElementException if the level does not exist.
    /// @throws IllegalStateException if the level is published.
    /// @throws SecurityException if the user is not the creator of the level.
    public ObjectLayer getObjectLayerFromLevel(String levelId, String userId) {

        Level level = levelService.getLevelById(levelId);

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
    /// @spec.effects Returns a defensive copy of the object stored at `pos` in `objectLayer`.
    /// @param objectLayer the object layer to inspect.
    /// @param pos the position of the object to retrieve.
    /// @return a copy of the object stored at `pos`.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries.
    /// @throws NoSuchElementException no object exists at `pos`.
    public PlacedObject getObjectAt(final ObjectLayer objectLayer, final Position pos){
        if(!validateCoordinates(pos)){
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if(!objectLayer.getObjects().containsKey(pos)){
            throw new NoSuchElementException("Object " + pos + " does not exist.");
        }

        return objectLayer.getObjectAt(pos);
    }

    /* GET OBJECT AT FOR LEVEL */

    /// Retrieves the object at the given position in the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a defensive copy of the object stored at position `pos` in the object layer of the level
    /// identified by `levelId`.
    /// @param levelId the id of the level.
    /// @param pos the position of the object to retrieve.
    /// @return a copy of the object stored at `pos` in the given level.
    /// @throws NoSuchElementException if the level does not exist
    /// or if no object exists at `pos`.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries.
    public PlacedObject getObjectAtForLevel(final String levelId, final Position pos){
        Level level = levelService.getLevelById(levelId);

        return getObjectAt(level.getObjectLayer(), pos);
    }

    /* ADD OBJECT */

    /// Returns a new object layer with a new object added at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a new `ObjectLayer` equal to `objectLayer`, except that it also contains `object` at position `pos`.
    /// @param objectLayer the original object layer.
    /// @param pos the position where the object must be added.
    /// @param object the object to add.
    /// @return a new object layer containing the added object.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries.
    /// @throws IllegalStateException if an object already exists at `pos`.
    public ObjectLayer addObject(final ObjectLayer objectLayer, final Position pos, final PlacedObject object) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (objects.containsKey(pos)){
            throw new IllegalStateException("Object " + pos + " already exists.");
        }

        objects.put(new Position(pos), new PlacedObject(object));
        return new ObjectLayer(objects);
    }


    /* ADD OBJECT TO LEVEL */

    ///
    /// Adds a placed object to a level's object layer.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects changes the level 'ObjectLayer' by adding a new 'PlacedObject' at a specific position.
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @param position the position of the placed object.
    /// @param placedObject the PlacedObject to be placed.
    /// @throws IllegalArgumentException if the position is invalid (i.e. x and/or y are out of bounds).
    /// @throws SecurityException if the user is not the creator of the level.
    /// @throws IllegalStateException if the level is already published or an object already exists at `position`.
    ///

    public ObjectLayer addObjectToLevel(String levelId, String userId, Position position, PlacedObject placedObject) {
        Level level = checkAndGetLevel(levelId, userId);

        ObjectLayer updatedObjectLayer = addObject(level.getObjectLayer(), position, placedObject);
        level.setObjectLayer(updatedObjectLayer);

        level.setNeedsRecompletionBeforePublish(true);

        levelRepository.save(level);

        return updatedObjectLayer;
    }


    /* REMOVE OBJECT */

    /// Returns a new object layer without the object at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a new `ObjectLayer` equal to `objectLayer`, except that the object at `pos` has been removed.
    /// @param objectLayer the original object layer.
    /// @param pos the position of the object to remove.
    /// @return a new object layer without the object at `pos`.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries.
    /// @throws NoSuchElementException if no object exists at `pos`.
    ///
    public ObjectLayer removeObject(final ObjectLayer objectLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (!objects.containsKey(pos)) {
            throw new NoSuchElementException("Object " + pos + " does not exist.");
        }

        objects.remove(pos);
        return new ObjectLayer(objects);
    }

    /* REMOVE OBJECT FROM LEVEL */

    ///
    /// Removes a placed object from a level's object layer.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects changes the level 'ObjectLayer' by removing the 'PlacedObject' at the specific position.
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @param position the position of the placed object.
    /// @return the object layer with the removed object.
    /// @throws IllegalArgumentException if the position is invalid (i.e. x and/or y are out of bounds).
    /// @throws SecurityException if the user is not the creator of the level.
    /// @throws IllegalStateException if the level is already published.
    /// @throws NoSuchElementException if no object exists at `pos`.
    ///
    public ObjectLayer removeObjectFromLevel(String levelId, String userId, Position position) {
        Level level = checkAndGetLevel(levelId, userId);

        ObjectLayer updatedObjectLayer = removeObject(level.getObjectLayer(), position);
        level.setObjectLayer(updatedObjectLayer);

        level.setNeedsRecompletionBeforePublish(true);

        levelRepository.save(level);

        return updatedObjectLayer;
    }

    /* HELPER FUNCTION - CHECK AND GET LEVEL */

    ///
    /// Retrieves the level from the database and checks basic conditions.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @param levelId the level ID.
    /// @param userId the user ID.
    /// @return the level corresponding to the given level ID.
    /// @throws IllegalStateException if the level is already published
    /// @throws SecurityException if the user is not the creator of the level;
    ///
    private Level checkAndGetLevel(String levelId, String userId) {
        Level level = levelService.getLevelById(levelId);

        if (level.isPublished()) {
            throw new IllegalStateException("Level " + levelId + " is already published. Cannot modify the object layer.");
        }

        String creatorSwitchId = level.getCreatorSwitchId();
        if (!userId.equals(creatorSwitchId)) {
            throw new SecurityException("User " + userId + " is not the creator of the level.");
        }

        return level;
    }


    /* UPDATE OBJECT PROPERTY */

    /// Returns a new object layer with the content of the object at the given position updated.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a new `ObjectLayer` equal to `objectLayer`, 
    /// except that the object at `pos` has updated content `content`.
    /// @param objectLayer the original object layer.
    /// @param pos the position of the object to update.
    /// @param content the new content of the object.
    /// @return a new object layer containing the updated object.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries or
    /// if `content` is invalid for that object type.
    /// @throws NoSuchElementException if no object exists at `pos`.
    public ObjectLayer updateObjectProperty(final ObjectLayer objectLayer, final Position pos, final ObjectType content) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if(!objectLayer.getObjects().containsKey(pos)){
            throw new NoSuchElementException("Object " + pos + " does not exist.");
        }

        PlacedObject currentObject = objectLayer.getObjectAt(pos);
        PlacedObject updatedObject = new PlacedObject(currentObject.getType(), content);

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        objects.put(new Position(pos), updatedObject);
        return new ObjectLayer(objects);
    }

    /* UPDATE OBJECT PROPERTY FOR LEVEL */

    /// Updates the property of an object in a specific level.
    /// @spec.requires nothing.
    /// @spec.modifies the level identified by `levelId`.
    /// @spec.effects If the level exists, is unpublished and `userId` matches the creator of the level,
    /// updates the object property at position `pos`, saves the updated level and returns the updated object layer.
    /// @param levelId the id of the level to update.
    /// @param userId the id of the user requesting the update.
    /// @param pos the position of the object to update.
    /// @param newContent the new content of the object as a string (must be a valid ObjectType name).
    /// @return the updated placed object.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries,
    /// or if `newContent` is not a valid ObjectType name,
    /// or if the content is invalid for the object type.
    /// @throws NoSuchElementException if the level does not exist or if no object exists at `pos`
    /// @throws IllegalStateException if the level is already published
    /// @throws SecurityException if the user is not the creator of the level;
    ///
    public PlacedObject updateObjectPropertyForLevel(final String levelId, final String userId,
        final Position pos, final String newContent){
            ObjectType content;
            try{
                content = ObjectType.valueOf(newContent);
            } catch(IllegalArgumentException e){
                throw new IllegalArgumentException("Invalid object content: " + newContent);
            }

            Level level = checkAndGetLevel(levelId, userId);

            ObjectLayer updatedLayer = updateObjectProperty(level.getObjectLayer(), pos, content);
            level.setObjectLayer(updatedLayer);

            level.setNeedsRecompletionBeforePublish(true);

            levelRepository.save(level);
            return updatedLayer.getObjectAt(pos);
        }
}