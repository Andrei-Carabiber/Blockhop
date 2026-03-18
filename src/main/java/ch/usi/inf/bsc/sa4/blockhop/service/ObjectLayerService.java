package ch.usi.inf.bsc.sa4.blockhop.service;

import org.springframework.beans.factory.annotation.Autowired;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.stereotype.Service;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;

import java.util.Map;

@Service
public class ObjectLayerService {

    private final LevelRepository levelRepository;

    private static final int MAP_WIDTH = 256;
    private static final int MAP_HEIGHT = 14;
    private final LevelService levelService;
    private final LevelRepository levelRepository;

    @Autowired
    public ObjectLayerService(LevelService levelService, LevelRepository levelRepository) {
        this.levelService = levelService;
        this.levelRepository = levelRepository;
    }

    @Autowired
    public ObjectLayerService(LevelRepository levelRepository){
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

    /* GET OBJECT AT */

    /// Returns the object stored at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a defensive copy of the object stored at `pos` in `objectLayer`.
    /// @param objectLayer the object layer to inspect.
    /// @param pos the position of the object to retrieve.
    /// @return a copy of the object stored at `pos`.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries or if no object exists at `pos`.
    public PlacedObject getObjectAt(final ObjectLayer objectLayer, final Position pos){
        if(!validateCoordinates(pos)){
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if(!objectLayer.getObjects().containsKey(pos)){
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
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
    /// @throws IllegalArgumentException if the level does not exist
    /// or if no object exists at `pos`, or if `pos` is outside the map boundaries.
    public PlacedObject getObjectAtForLevel(final String levelId, final Position pos){
        Level level = levelRepository.findById(levelId).orElseThrow(
            () -> new IllegalArgumentException("Level not found.")
        );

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
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries or if an object already exists at `pos`.
    public ObjectLayer addObject(final ObjectLayer objectLayer, final Position pos, final PlacedObject object) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (objects.containsKey(pos)){
            throw new IllegalArgumentException("Object " + pos + " already exists.");
        }

        objects.put(new Position(pos), new PlacedObject(object));
        return new ObjectLayer(objects);
    }


    /* ADD OBJECT TO LEVEL */

    //
    // Adds an ObjectLayer to a Level.
    // @spec.requires nothing.
    // @spec.modifies nothing.
    // @spec.effects nothing.
    // @param levelId the level ID.
    // @param userId the user ID.
    // @param addObjectDto the dto object containing data.
    // @throws IllegalArgumentException if the position is invalid,
    // if the user is not the creator of the level, or if the level
    // is already published.
    //

    public void addObjectToLevel(String levelId, String userId, AddObjectDto addObjectDto) {
        Position pos = addObjectDto.position();
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Level level =  levelService.getLevelById(levelId);

        String creatorSwitchId = level.getCreatorSwitchId();
        if (!userId.equals(creatorSwitchId)) {
            throw new IllegalArgumentException("User " + userId + " is not the creator of the level.");
        }

        if (level.isPublished()) {
            throw new IllegalArgumentException("Level " + levelId + " is already published. Cannot add object.");
        }

        ObjectLayer updatedObjectLayer = addObject(level.getObjectLayer(), addObjectDto.position(), addObjectDto.placedObject());
        level.setObjectLayer(updatedObjectLayer);

        levelRepository.save(level);
    }


    /* REMOVE OBJECT */

    /// Returns a new object layer without the object at the given position.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns a new `ObjectLayer` equal to `objectLayer`, except that the object at `pos` has been removed.
    /// @param objectLayer the original object layer.
    /// @param pos the position of the object to remove.
    /// @return a new object layer without the object at `pos`.
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries or if no object exists at `pos`.
    public ObjectLayer removeObject(final ObjectLayer objectLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        Map<Position, PlacedObject> objects = objectLayer.getObjects();
        if (!objects.containsKey(pos)) {
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
        }

        objects.remove(pos);
        return new ObjectLayer(objects);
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
    /// @throws IllegalArgumentException if `pos` is outside the map boundaries, if no object exists at `pos`,
    /// or if `content` is invalid for that object type.
    public ObjectLayer updateObjectProperty(final ObjectLayer objectLayer, final Position pos, final ObjectType content) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        if(!objectLayer.getObjects().containsKey(pos)){
            throw new IllegalArgumentException("Object " + pos + " does not exist.");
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
    /// updates the object property at position `pos`, saves the updated level and returns `true`.
    /// Otherwise, returns `false`.
    /// @param levelId the id of the level to update.
    /// @param userId the id of the user requesting the update.
    /// @param pos the position of the object to update.
    /// @param content the new content of the object.
    /// @return `true` if the update succeeds, `false` if the user is not the creator or
    /// the level is already published.
    /// @throws IllegalArgumentException if the level does not exist, if `pos` is outside the map boundaries,
    /// if no object exists at `pos` or if `content` is invalid for the object type.
    public boolean updateObjectPropertyForLevel(final String levelId, final String userId,
        final Position pos, final ObjectType content){
            Level level = levelRepository.findById(levelId).orElseThrow(
                () -> new IllegalArgumentException("Level not found.")
            );

            if(!level.getCreatorSwitchId().equals(userId) || level.isPublished()){
                return false;
            }

            ObjectLayer updatedLayer = updateObjectProperty(level.getObjectLayer(), pos, content);
            level.setObjectLayer(updatedLayer);

            levelRepository.save(level);
            return true;
        }
}