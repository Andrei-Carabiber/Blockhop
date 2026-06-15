/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.RemoveObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerBatchUpdateDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateObjectPropertyDto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;

import java.util.List;

///
/// REST controller for managing objects within a level's object layer
///
@RestController
@RequestMapping("/levels")
public class ObjectLayerController {

    ///The service used to manage object layer operations.
    private final ObjectLayerService objectLayerService;

    ///
    /// Constructs a new ObjectLayerController with the given ObjectLayerService.
    /// @param objectLayerService the service used to manage object layer operations.
    ///
    @Autowired
    public ObjectLayerController(final ObjectLayerService objectLayerService) {
        this.objectLayerService = objectLayerService;
    }

    ///
    /// Adds the given object to the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies the given level (using levelId).
    /// @spec.effects changes the level 'ObjectLayer'
    ///               by adding a new 'PlacedObject' at a specific position.
    /// @param levelId the level id.
    /// @param addObjectDto the dto object containing the data
    ///                     for placing the PlacedObject at
    ///                     the right position.
    /// @param authentication the id of the user
    /// @return ResponseEntity with:
    /// - 200 OK and an ObjectLayerObjectDto for the frontend
    /// - 400 Bad Request if the coordinates are invalid
    /// - 403 Forbidden if the user is not the creator of the level
    /// - 409 Conflict if the level is already published
    ///        or an object already exists at that position
    ///
    @PostMapping("/{id}/objects")
    public ResponseEntity<ObjectLayerObjectDto> postObject(
            @PathVariable("id") final String levelId,
            @RequestBody final AddObjectDto addObjectDto,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();

        final ObjectType objectType = addObjectDto.type();

        objectLayerService.addObjectToLevel(levelId, userId, addObjectDto.x(), addObjectDto.y(), objectType);

        final ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(addObjectDto.x(),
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
    /// @spec.effects changes the level 'ObjectLayer'
    ///               by removing the 'PlacedObject' at the specific position.
    /// @param levelId the level id.
    /// @param removeObjectDto the dto object containing
    ///                        the data for removing the PlacedObject
    ///                        at the right position.
    /// @param authentication the id of the user
    /// @return ResponseEntity with:
    /// - 200 OK and an ObjectLayerObjectDto for the frontend
    /// - 400 Bad Request if the coordinates are invalid
    /// - 403 Forbidden if the user is not the creator of the level
    /// - 404 Not Found if the level does not exist or no
    ///         object exists at that position
    /// - 409 Conflict if the level is already published
    ///
    @DeleteMapping("/{id}/objects")
    public ResponseEntity<ObjectLayerObjectDto> deleteObject(
            @PathVariable("id") final String levelId,
            @RequestBody final RemoveObjectDto removeObjectDto,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();

        objectLayerService.removeObjectFromLevel(levelId, userId, removeObjectDto.x(), removeObjectDto.y());

        final ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(
                removeObjectDto.x(),
                removeObjectDto.y(),
                removeObjectDto.objectType(),
                ObjectType.NONE
        );

        return ResponseEntity.ok(objectLayerObjectDto);
    }

    ///
    /// Applies several object layer changes to the specified level.
    ///
    /// @param levelId the level id.
    /// @param updateDto the ordered object layer operations to apply.
    /// @param authentication the authenticated user.
    /// @return 204 No Content when the batch is saved.
    ///
    @PatchMapping("/{id}/objects/batch")
    public ResponseEntity<Void> updateObjectsBatch(
            @PathVariable("id") final String levelId,
            @RequestBody final ObjectLayerBatchUpdateDto updateDto,
            final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        objectLayerService.applyObjectLayerBatchForLevel(levelId, userId, updateDto.operations());

        return ResponseEntity.noContent().build();
    }

    ///
    /// Returns the object layer of the given level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns the object layer of the level identified by `id`.
    /// @param levelId the id of the level.
    /// @return ResponseEntity with:
    /// - 200 OK and the object layer of the level
    /// - 404 Not Found if the level does not exist
    ///
    @GetMapping("/{id}/objectlayer")
    public ResponseEntity<ObjectLayerDto> getObjectLayer(
            @PathVariable("id") final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        final ObjectLayer objectLayer = objectLayerService.getObjectLayerFromLevel(levelId, userId);

        final List<ObjectLayerObjectDto> objects = objectLayer.getObjects().entrySet().stream()
            .map(e -> new ObjectLayerObjectDto(
                e.getKey().getX(),
                e.getKey().getY(),
                e.getValue().getType(),
                e.getValue().getContent()
            ))
            .toList();
        final ObjectLayerDto objectLayerDto = new ObjectLayerDto(objects);

        return ResponseEntity.ok(objectLayerDto);
    }

    ///
    /// Returns the object at the given position in the specified level.
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects Returns the object stored at position
    ///               (`x`, `y`) in the level identified by `id`,
    /// if such object exists.
    /// @param levelId the id of the level.
    /// @param x the x coordinate.
    /// @param y the y coordinate.
    /// @return ResponseEntity with:
    /// - 200 OK and the object at the given position if found
    /// - 400 Bad Request if the coordinates are invalid
    /// - 404 Not Found if the level does not exist
    ///         or no object exists at that position
    ///
    @GetMapping("/{id}/objects/{x}/{y}")
    public ResponseEntity<ObjectLayerObjectDto> getObjectAt(
            @PathVariable("id") final String levelId,
            @PathVariable final int x,
            @PathVariable final int y){

        final PlacedObject object = objectLayerService.getObjectAtForLevel(levelId, x, y);

        final ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(
                x,
                y,
                object.getType(),
                object.getContent()
        );

        return ResponseEntity.ok(objectLayerObjectDto);
    }

    ///
    /// Updates the properties of the object
    ///  at the given position in the specified level.
    ///
    /// @param levelId       the id of the level
    /// @param x             the x coordinate
    /// @param y             the y coordinate
    /// @param authentication the authenticated user
    /// @param dto           the DTO containing the new object content
    /// @return 200 OK with updated object, 400 if invalid,
    ///        403 if not creator, 404 if not found,
    ///        409 if already published
    ///
    @PatchMapping("/{id}/objects/{x}/{y}")
    public ResponseEntity<ObjectLayerObjectDto> updateObjectProperty(
        @PathVariable("id") final String levelId,
        @PathVariable final int x,
        @PathVariable final int y,
        @RequestBody final UpdateObjectPropertyDto dto,
        final OAuth2AuthenticationToken authentication) {

        final String userId = authentication.getPrincipal().getName();
        final PlacedObject updatedObject = objectLayerService.updateObjectPropertyForLevel(levelId, userId, x, y, dto.newContent());
        final ObjectLayerObjectDto objectLayerObjectDto = new ObjectLayerObjectDto(
                x,
                y,
                updatedObject.getType(),
                updatedObject.getContent()
        );
        return ResponseEntity.ok(objectLayerObjectDto);
    }
}
