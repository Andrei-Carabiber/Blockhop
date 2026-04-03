package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.*;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/levels")
public class ObjectLayerController {
    private final ObjectLayerService objectLayerService;

    @Autowired
    public ObjectLayerController(ObjectLayerService objectLayerService) {
        this.objectLayerService = objectLayerService;
    }

    ///
    /// Adds the given object to the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects changes the level 'ObjectLayer' by adding a new 'PlacedObject' at a specific position.
    /// @param id the level id.
    /// @param addObjectDto the dto object containing the data for placing the PlacedObject at the right position.
    /// @param authentication the id of the user
    /// @return ResponseEntity with:
    /// - 200 OK and an ObjectLayerObjectDto for the frontend
    /// - 400 Bad Request if the coordinates are invalid
    /// - 403 Forbidden if the user is not the creator of the level
    /// - 409 Conflict if the level is already published or an object already exists at that position
    ///
    @PostMapping("/{id}/objects")
    public ResponseEntity<ObjectLayerObjectDto> postObject(
        @PathVariable String id,
        @RequestBody AddObjectDto addObjectDto,
        OAuth2AuthenticationToken authentication) {
        Position pos = new Position(addObjectDto.x(), addObjectDto.y());

        String userId = authentication.getPrincipal().getName();

        ObjectType objectType = addObjectDto.type();

        PlacedObject placedObject = new PlacedObject(objectType, ObjectType.NONE);

        objectLayerService.addObjectToLevel(id, userId, pos, placedObject);

        ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(addObjectDto.x(),
                addObjectDto.y(),
                objectType,
                ObjectType.NONE
        );

        return ResponseEntity.ok(objectLayerObjectDto);
    }

    ///
    /// Removes the given object of the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects changes the level 'ObjectLayer' by removing the 'PlacedObject' at the specific position.
    /// @param id the level id.
    /// @param removeObjectDto the dto object containing the data for removing the PlacedObject at the right position.
    /// @param authentication the id of the user
    /// @return ResponseEntity with:
    /// - 200 OK and an ObjectLayerObjectDto for the frontend
    /// - 400 Bad Request if the coordinates are invalid
    /// - 403 Forbidden if the user is not the creator of the level
    /// - 404 Not Found if the level does not exist or no object exists at that position
    /// - 409 Conflict if the level is already published
    ///
    @DeleteMapping("/{id}/objects")
    public ResponseEntity<ObjectLayerObjectDto> deleteObject(
        @PathVariable String id,
        @RequestBody RemoveObjectDto removeObjectDto,
        OAuth2AuthenticationToken authentication) {
        Position pos = new Position(removeObjectDto.x(), removeObjectDto.y());

        String userId = authentication.getPrincipal().getName();

        objectLayerService.removeObjectFromLevel(id, userId, pos);

        ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(
                removeObjectDto.x(),
                removeObjectDto.y(),
                removeObjectDto.objectType(),
                ObjectType.NONE
        );

        return ResponseEntity.ok(objectLayerObjectDto);
    }

    ///
    /// Returns the object layer of the given level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns the object layer of the level identified by `id`.
    /// @param id the id of the level.
    /// @return ResponseEntity with:
    /// - 200 OK and the object layer of the level
    /// - 404 Not Found if the level does not exist
    ///
    @GetMapping("/{id}/objectlayer")
    public ResponseEntity<ObjectLayerDto> getObjectLayer(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        String userId = authentication.getPrincipal().getName();
        ObjectLayer objectLayer = objectLayerService.getObjectLayerFromLevel(id, userId);

        List<ObjectLayerObjectDto> objects = objectLayer.getObjects().entrySet().stream()
            .map(e -> new ObjectLayerObjectDto(
                e.getKey().getX(),
                e.getKey().getY(),
                e.getValue().getType(),
                e.getValue().getContent()
            ))
            .collect(Collectors.toList());
        ObjectLayerDto objectLayerDto = new ObjectLayerDto(objects);

        return ResponseEntity.ok(objectLayerDto);
    }

    ///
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
    ///
    @GetMapping("/{id}/objects/{x}/{y}")
    public ResponseEntity<ObjectLayerObjectDto> getObjectAt(@PathVariable String id, @PathVariable int x, @PathVariable int y){
        Position pos = new Position(x, y);

        PlacedObject object = objectLayerService.getObjectAtForLevel(id, pos);

        ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(
                x,
                y,
                object.getType(),
                object.getContent()
        );

        return ResponseEntity.ok(objectLayerObjectDto);
    }

    ///
    /// Updates the properties of the object at the given position in the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies the object at position (`x`, `y`) in the level identified by `id`,
    /// if the update is allowed.
    /// @spec.effects If the request is valid and the user is allowed to edit the level,
    /// updates the object property and returns the updated object.
    /// @param id the id of the level.
    /// @param x the x coordinate.
    /// @param y the y coordinate.
    /// @param authentication the id of the user
    /// @param dto the dto containing the user id and the new object content.
    /// @return ResponseEntity with:
    /// - 200 OK and the updated object data wrapped in a ObjectLayerObjectDto if the update succeeds.
    /// - 400 Bad Request if the coordinates or the new content are invalid
    /// - 403 Forbidden if the user is not the creator
    /// - 404 Not Found if the level does not exist or no object exists at that position
    /// - 409 Conflict if the level is already published
    ///
    @PatchMapping("/{id}/objects/{x}/{y}")
    public ResponseEntity<ObjectLayerObjectDto> updateObjectProperty(
        @PathVariable String id,
        @PathVariable int x,
        @PathVariable int y,
        @RequestBody UpdateObjectPropertyDto dto,
        OAuth2AuthenticationToken authentication) {

        String userId = authentication.getPrincipal().getName();
        Position pos = new Position(x, y);
        ObjectType newContent = ObjectType.valueOf(dto.newContent());
        objectLayerService.updateObjectPropertyForLevel(id, userId, pos, newContent);
        PlacedObject updatedObject = objectLayerService.getObjectAtForLevel(id, pos);

        ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(
                x,
                y,
                updatedObject.getType(),
                updatedObject.getContent()
        );
        return ResponseEntity.ok(objectLayerObjectDto);
    }
}
