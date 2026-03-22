package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldLayerDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;


@Service
public class WorldLayerService {

    private static final int MAP_WIDTH = WorldLayer.WIDTH;
    private static final int MAP_HEIGHT = WorldLayer.HEIGHT;
    public static final Set<Integer> GROUND_GIDS = Set.of(
            1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,
            21,22,23,24,26,28,31,33,38,39,43,48,49,51,52,53,58,59
    );
    private final LevelRepository levelRepository;


    @Autowired
    public WorldLayerService(LevelRepository levelRepository) {
        this.levelRepository = levelRepository;
    }


    /// Retrieves a tile at given position
    ///
    /// @param pos        the position of the tile
    /// @param worldLayer the object of which tile we are retrieving
    /// @spec.requires nothing
    ///
    /// @return an integer representing the gid of the tile in that position
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public int getTileAt(final WorldLayer worldLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        return worldLayer.getTile(pos.getX(), pos.getY());
    }

    /// Checks if a position is within world layer boundaries
    ///
    /// @param pos a position
    /// @spec.requires nothing
    /// @spec.effects Returns true if pos is within bounds, false otherwise
    public boolean validateCoordinates(final Position pos) {
        return pos.getX() >= 0 && pos.getX() < MAP_WIDTH
                && pos.getY() >= 0 && pos.getY() < MAP_HEIGHT;
    }



    ///  Updates the world layer for a level and returns the updated world layer
    ///
    /// @param levelID a string representing the id of the level
    /// @param userID a string representing the id of the user
    /// @param pos the position to modify
    /// @param gid the gid to place in the position
    /// @spec.requires
    ///       - the level must exist
    ///       - the level must be unpublished
    ///       - the requesting user must be the creator of the level
    ///       - the provided position must be within valid bounds
    ///       - the gid must correspond to a valid ground tile
    /// @spec.effects saves the new level and changes the worldLayer object related to that level
    /// @return the updated {@link WorldLayer}
    /// @throws NoSuchElementException if the level does not exist
    /// @throws IllegalArgumentException if the position is invalid or if the gid is not a valid ground tile
    /// @throws SecurityException if the user is not the owner of the level
    /// @throws IllegalStateException if the level is already published
    public WorldLayer updateWorldLayerTileForLevel(
            final String levelID,
            final String userID,
            final Position pos,
            final int gid
    ){

        Optional<Level> levelopt = levelRepository.findById(levelID);

        Level level = levelopt.orElseThrow(() -> new NoSuchElementException("Level not found"));
        if (level.isPublished()){
            throw new IllegalStateException("Level already published");
        }
        else if (!level.getCreatorSwitchId().equals(userID)) {
            throw new SecurityException("Level not owned by user");
        }
        if(!validateCoordinates(pos)){
          throw new IllegalArgumentException("Invalid coordinates");
        }
        if (!GROUND_GIDS.contains(gid)) {
            throw new IllegalArgumentException("Only ground tiles allowed in world layer");
        }

        level.setNeedsRecompletionBeforePublish(true);
        WorldLayer worldLayer = level.getWorldLayer();
        worldLayer.setTile(pos.getX(), pos.getY(), gid);
        level.setWorldLayer(worldLayer);

        levelRepository.save(level);

        return level.getWorldLayer();


    }

    //Jana
    // Jana

    /// Returns a new world layer with the tile at the given position updated.
    /// 
    /// @param worldLayer the world layer
    /// @param pos        the position
    /// @param gid        the gid of the tile
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a new WorldLayer equal to worldLayer except the tile at
    ///               pos is set to gid
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public WorldLayer setTileAt(final WorldLayer worldLayer, final Position pos, final int gid) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        WorldLayer copy = new WorldLayer(worldLayer);
        copy.setTile(pos.getX(), pos.getY(), gid);
        return copy;
    }

    /// Returns a new world layer with the tile at the given position cleared
    /// 
    /// @param worldLayer the world layer
    /// @param pos        the position
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a new WorldLayer equal to worldLayer except the tile at
    ///               pos is set to 0
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public WorldLayer clearTileAt(final WorldLayer worldLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is outside the map boundaries.");
        }

        WorldLayer copy = new WorldLayer(worldLayer);
        copy.setTile(pos.getX(), pos.getY(), 0);

        return copy;
    }

    /// Clears a tile in the world layer of a specific level.
    ///
    /// @param levelId the id of the level
    /// @param pos     the position of the tile to clear
    /// @param userId  the id of the user requesting the operation
    ///
    /// @spec.requires levelId, pos, and userId are not null
    ///
    /// @spec.modifies the world layer of the specified level stored in the
    ///                repository
    ///
    /// @spec.effects retrieves the level identified by levelId, verifies that the
    ///               userId matches the creator of the level, verifies that the
    ///               level is not published, clears the tile at position pos in the
    ///               world layer (setting it to 0), updates the level with the
    ///               modified world layer, and persists the changes
    ///
    /// @throws IllegalArgumentException if the level does not exist or if pos
    ///              is invalid
    /// @throws IllegalStateException if the user is not the creator of the
    ///              level or if the level is published
    public void clearWorldLayerTileForLevel(String levelId, Position pos, String userId) {

        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Level not found"));

        // correct field name from YOUR class
        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new IllegalStateException("Not the creator");
        }

        if (level.isPublished()) {
            throw new IllegalStateException("Cannot edit published level");
        }

        WorldLayer current = level.getWorldLayer();

        WorldLayer updated = clearTileAt(current, pos);

        level.setWorldLayer(updated);

        levelRepository.save(level);
    }

    /// Retrieves the world layer of a specific level.
    ///
    /// @param levelId the id of the level
    /// @param userId  the id of the requesting user
    ///
    /// @spec.requires levelId and userId are not null
    /// @spec.modifies nothing
    ///
    /// @spec.effects retrieves the level identified by levelId, verifies that the
    ///               userId is allowed to access the level (creator or published),
    ///               and returns the world layer of the level
    ///
    /// @throws IllegalArgumentException if the level does not exist
    /// @throws IllegalStateException if access is not allowed
    public WorldLayer getWorldLayerForLevel(String levelId, String userId) {

        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Level not found"));

        // access rule: either creator OR published
        if (!level.isPublished() && !level.getCreatorSwitchId().equals(userId)) {
            throw new IllegalStateException("Access denied");
        }

        // returns defensive copy (already handled inside Level)
        return level.getWorldLayer();
    }
}