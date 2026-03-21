package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateObjectPropertyDto;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/levels")
public class ObjectLayerController {
    private final ObjectLayerService objectLayerService;
    private final LevelService levelService;

    @Autowired
    public ObjectLayerController(ObjectLayerService objectLayerService, LevelService levelService){
        this.objectLayerService = objectLayerService;
        this.levelService = levelService;
    }

    ///
    /// Adds the given object to the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @param id the level id.
    /// @param addObjectDto the dto object containing the data for placing the PlacedObject at the right position.
    /// @return ResponseEntity with:
    /// - 200 OK and the object sent
    /// - 400 Bad Request if the coordinates are invalid or if the level is already published
    /// - 403 Forbidden if the user is not the creator of the level
    ///
    @PostMapping("/{id}/objects")
    public ResponseEntity<PlacedObject> postObject(@PathVariable String id,
                                                   @RequestBody AddObjectDto addObjectDto) {
        Position pos;
        try {
            pos = new Position(addObjectDto.x(), addObjectDto.y());
        }  catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        ObjectType objectType = addObjectDto.type();

        PlacedObject placedObject = new PlacedObject(objectType, ObjectType.NONE);

        try{
            objectLayerService.addObjectToLevel(id, addObjectDto.userId(), pos, placedObject);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(placedObject);
    }



    /// Returns the object at the given position in the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns the object stored at position (`x`, `y`) in the level identified by `id`,
    /// if such object exists.
    /// @param id the id of the level.
    /// @param x the x coordinate.
    /// @param y the y coordinate.
    /// @return ResponseEntity with:
    /// - 200 OK and the object at the given position if found
    /// - 400 Bad Request if the coordinates are invalid
    /// - 404 Not Found if the level does not exist or no object exists at that position
    @GetMapping("/{id}/objects/{x}/{y}")
    public ResponseEntity<PlacedObject> getObjectAt(@PathVariable String id, @PathVariable int x, @PathVariable int y){
        Position pos;
        try{
            pos = new Position(x, y);
        } catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }

        if(!objectLayerService.validateCoordinates(pos)){
            return ResponseEntity.badRequest().build();
        }
        
        try{
            PlacedObject object = objectLayerService.getObjectAtForLevel(id, pos);
            return ResponseEntity.ok(object);
        } catch(IllegalArgumentException e){
            return ResponseEntity.notFound().build();
        }
    }

    /// Updates the properties of the object at the given position in the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies the object at position (`x`, `y`) in the level identified by `id`,
    /// if the update is allowed.
    /// @spec.effects If the request is valid and the user is allowed to edit the level,
    /// updates the object property and returns the updated object.
    /// @param id the id of the level.
    /// @param x the x coordinate.
    /// @param y the y coordinate.
    /// @param dto the dto containing the user id and the new object content.
    /// @return ResponseEntity with:
    /// - 200 OK and the updated object if the update succeeds
    /// - 400 Bad Request if the coordinates or the new content are invalid
    /// - 403 Forbidden if the user is not the creator or the level is already published
    /// - 404 Not Found if the level does not exist or no object exists at that position
    @PatchMapping("/{id}/objects/{x}/{y}")
    public ResponseEntity<PlacedObject> updateObjectProperty(
            @PathVariable String id,
            @PathVariable int x,
            @PathVariable int y,
            @RequestBody UpdateObjectPropertyDto dto) {
        final Position pos;
        try {
            pos = new Position(x, y);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        if(!objectLayerService.validateCoordinates(pos)){
            return ResponseEntity.badRequest().build();
        }

        final PlacedObject currentObject;
        try {
            currentObject = objectLayerService.getObjectAtForLevel(id, pos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        final ObjectType content;
        try {
            content = ObjectType.valueOf(dto.newContent().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        try {
            new PlacedObject(currentObject.getType(), content);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        boolean updated = objectLayerService.updateObjectPropertyForLevel(
            id,
            dto.userId(),
            pos,
            content
        );

        if (!updated) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(objectLayerService.getObjectAtForLevel(id, pos));
    }
}