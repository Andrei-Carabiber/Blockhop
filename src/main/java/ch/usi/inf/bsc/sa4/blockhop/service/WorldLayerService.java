package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import org.springframework.stereotype.Service;


@Service
public class WorldLayerService {

    private static final int MAP_WIDTH = WorldLayer.WIDTH;
    private static final int MAP_HEIGHT = WorldLayer.HEIGHT;



    //Nicolo
    /// Retrieves a tile at given position
    ///
    /// @param pos the position of the tile
    /// @param worldLayer the object of which tile we are retrieving
    /// @param pos position of tile in worldLayer
    /// @spec.requires nothing
    ///
    /// @return an integer representing the gid of the tile in that position
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public int getTileAt(final WorldLayer worldLayer, final Position pos){
        if (!validateCoordinates(pos)){
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        return worldLayer.getTile(pos.getX(), pos.getY());
    }

    /// Checks if a position is within world layer boundaries
    ///
    /// @param pos a position 
    /// @spec.requires nothing
    /// @spec.effects Returns true if pos is within bounds, false otherwise
    public boolean validateCoordinates(final Position pos){
        return pos.getX() >= 0 && pos.getX() < MAP_WIDTH
            && pos.getY() >= 0 && pos.getY() < MAP_HEIGHT;
    }

    //Jana

    /// Returns a new world layer with the tile at the given position updated.
    /// 
    /// @param worldLayer the world layer
    /// @param pos the position
    /// @param gid the gid of the tile
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a new WorldLayer equal to worldLayer except the tile at pos is set to gid
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public WorldLayer setTileAt(final WorldLayer worldLayer, final Position pos, final int gid){
        if(!validateCoordinates(pos)){
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }
       

        WorldLayer copy = new WorldLayer(worldLayer);
        copy.setTile(pos.getX(), pos.getY(), gid);
        return copy;
    }

    ///Returns a new world layer with the tile at the given position cleared
    /// 
    /// @param worldLayer the world layer
    /// @param pos the position
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a new WorldLayer equal to worldLayer except the tile at pos is set to 0
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public WorldLayer clearTileAt(final WorldLayer worldLayer, final Position pos) {
        if(!validateCoordinates(pos)){
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        WorldLayer copy = new WorldLayer(worldLayer);
        copy.setTile(pos.getX(), pos.getY(), 0);

        return copy;
    }
}