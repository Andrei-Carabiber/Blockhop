package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.WorldLayerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WorldLayerService {

    private final WorldLayerRepository worldLayerRepository;

    public WorldLayerService(WorldLayerRepository worldLayerRepository) {
        this.worldLayerRepository = worldLayerRepository;
    }



    //Nicolo
    /// Retrieves a tile by its world layer id
    ///
    /// @param pos the position of the tile
    /// @param worldLayerId the id of the world layer
    /// @spec.requires nothing
    ///
    /// @return an integer representing the gid of the tile in that position
    /// @throws RuntimeException if the world layer is not found
    public int getTileAtById(Position pos, String worldLayerId){
        validateCoordinates(pos.getX(), pos.getY());
        Optional<WorldLayer> worldOpt = worldLayerRepository.findById(worldLayerId);
        if(worldOpt.isEmpty()){
            throw new RuntimeException("WorldLayer not found with Id: " + worldLayerId);
        }
        WorldLayer world = worldOpt.get();

        return world.getTile(pos.getX(),pos.getY());
    }

    /// Checks if a position is within world layer boundaries
    ///
    /// @param x an integer
    /// @param y an integer
    /// @spec.requires nothing
    ///
    /// @throws IllegalArgumentException if the position is out of bounds
    public void validateCoordinates(int x, int y){
        if (x < 0 || x >= WorldLayer.WIDTH || y < 0 || y >= WorldLayer.HEIGHT) {
            throw new IllegalArgumentException("Position outside of bounds of world layer");
        }
    }

    //Jana

    ///Sets the tile at a given position in a world layer
    /// 
    /// @param pos the position of the tile
    /// @param worldLayerId the id of the world layer
    /// @param gid the gid of the tile
    /// @spec.requires nothing
    /// @spec.modifies the world laeyr stored in the repository
    /// @spec.effects updated the tile at coordinates (pos.x,pox.y) with gid 
    /// @throws RuntimeException if the world layer is not found
    public void setTileAt(Position pos, String worldLayerId, int gid){
        WorldLayer world = worldLayerRepository.findById(worldLayerId).orElseThrow(() -> new RuntimeException("WorldLayer not found with Id: " + worldLayerId));

        world.setTile(pos.getX(), pos.getY(), gid);
        worldLayerRepository.save(world);
    }

    ///Clears the tile at a given position in a world layer.
    /// 
    /// @param pos the position of the tile
    /// @param worldLayerId the id of the world layer
    /// @spec.requires nothing
    /// @spec.modifies the world layer stored in repository
    /// @spec.effects sets the tile at coordinates (pos.x,pos.y) to 0 (empty tile)
    /// @throws RuntimeException if the world layer is not found
    public void clearTileAt(Position pos, String worldLayerId) {
        
        WorldLayer world = worldLayerRepository.findById(worldLayerId).orElseThrow(()-> new RuntimeException("WorldLayer not found with Id: " + worldLayerId));

        world.setTile(pos.getX(), pos.getY(), 0);
        worldLayerRepository.save(world);
    }
}