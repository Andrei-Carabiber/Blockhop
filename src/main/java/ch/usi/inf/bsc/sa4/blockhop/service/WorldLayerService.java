package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;


@Service
public class WorldLayerService {

    private static final int MAP_WIDTH = WorldLayer.WIDTH;
    private static final int MAP_HEIGHT = WorldLayer.HEIGHT;
    private static final Set<Integer> GROUND_GIDS = Set.of(
            1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,
            21,22,23,24,26,28,31,33,38,39,43,48,49,51,52,53,58,59
    );
    private final LevelRepository levelRepository;
    private final AttemptRepository attemptRepository;

    @Autowired
    public WorldLayerService(LevelRepository levelRepository, AttemptRepository attemptRepository) {
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
    }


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


    // editing the world layer after creator completion must
    // invalidate publishability until the level is completed again
    //TODO customize throws
    public void updateWorldLayerTileForLevel(
            final String levelID,
            final String userID,
            final Position pos,
            final int gid
    ){

        Optional<Level> levelopt = levelRepository.findById(levelID);

        Level level = levelopt.orElseThrow(() -> new IllegalArgumentException("Level not found"));
        if (level.isPublished()){
            throw new IllegalArgumentException("Level already published");
        }
        else if (!level.getCreatorSwitchId().equals(userID)) {
            throw new IllegalArgumentException("Level not owned by user");
        }
        if(!validateCoordinates(pos)){
          throw new IllegalArgumentException("Invalid coordinates");
        }
        if (gid != 0 && !GROUND_GIDS.contains(gid)) {
            throw new IllegalArgumentException("Only ground tiles allowed in world layer");
        }

//      if(level.completed){
//          level.setCompleted(false);
//      }
        level.getWorldLayer().setTile(pos.getX(), pos.getY(), gid);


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