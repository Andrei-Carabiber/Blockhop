package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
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
        
        try{
            PlacedObject object = objectLayerService.getObjectAtForLevel(id, pos);
            return ResponseEntity.ok(object);
        } catch(IllegalArgumentException e){
            return ResponseEntity.notFound().build();
        }
    }
}