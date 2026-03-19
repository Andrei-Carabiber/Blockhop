package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateObjectPropertyDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/levels")
public class ObjectLayerController {
    private final ObjectLayerService objectLayerService;

    @Autowired
    public ObjectLayerController(ObjectLayerService objectLayerService){
        this.objectLayerService = objectLayerService;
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