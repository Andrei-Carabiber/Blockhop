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


package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldLayerBatchOperationDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileDeleteDTO;

import java.util.NoSuchElementException;
import java.util.List;
import java.util.Optional;
import java.util.Set;


/// Service responsible for managing operations on WorldLayer objects
/// associated with Levels, including retrieval, updates, and validation.
@Service
public class WorldLayerService {

    /// Width of the world layer grid.
    private static final int MAP_WIDTH = WorldLayer.WIDTH;

    /// Height of the world layer grid.
    private static final int MAP_HEIGHT = WorldLayer.HEIGHT;

    /// Set of valid ground tile GIDs allowed in world layer.
    public static final Set<Integer> GROUND_GIDS = Set.of(
            0, 1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14, 15, 16, 33, 51, 52, 53, 61,
            27, 31, 127, 138, 139, 140, 141, 142, 143, 144, 145, 146,
            147, 148, 149, 150, 151, 152, 153, 154, 155, 156, 157, 158, 159,
            160, 161, 162, 163, 164, 165, 166, 167, 168, 169, 170, 171, 172,
            173, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183, 184, 185,
            186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197, 198,
            199, 200, 201, 202, 203, 204, 205, 206, 207, 208, 209, 210, 211,
            212, 213, 214, 215, 216, 217, 218, 219, 220, 221, 222, 223, 224,
            225, 226, 227, 228, 229, 230, 231, 232, 233, 234, 235, 236, 237,
            238, 239, 240, 241, 242, 243, 244, 245, 246, 247, 248, 249, 250,
            251, 252, 253, 254, 255, 256, 257, 258, 259, 260, 261, 262, 263,
            264, 265, 266, 267, 268, 269, 270, 271, 272, 273, 274, 275, 276,
            277, 278, 279, 280, 281, 282, 283, 284, 285, 286, 287, 288, 289,
            290, 291, 292, 293, 294, 295, 296, 297, 298, 299, 300, 301, 302,
            303, 304, 305
    );

    /// Repository used to access and persist Level entities.
    private final LevelRepository levelRepository;
    /// Repository used to access and persist Attempt entities.
    private final AttemptRepository attemptRepository;

    /// Repository used to perform operations on Levels.
    private final LevelService levelService;

    /// Error message constant for when a level is not found in the repository.
    private static final String ERR_LEVEL_NOT_FOUND = "Level not found";

    /// Error message prefix for out-of-bounds position.
    private static final String POSITION_OUT_OF_BOUNDS = "Position ";

    /// Error message suffix for out-of-bounds position.
    private static final String OUT_OF_BOUNDS_SUFFIX = " is outside the map boundaries.";

    /// Operation name used for setting a tile in a batch save.
    private static final String UPDATE_OPERATION = "update";

    /// Operation name used for clearing a tile in a batch save.
    private static final String REMOVE_OPERATION = "remove";


    /// Constructs the service with the given repositories.
    ///
    /// @param levelRepository repository used to access levels
    /// @param attemptRepository repository used to access attempts
    @Autowired
    public WorldLayerService(final LevelRepository levelRepository, final AttemptRepository attemptRepository, final LevelService levelService) {
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
        this.levelService = levelService;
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
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX );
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

    /// Updates the world layer tile for a level.
    /// @param levelID the id of the level
    /// @param userID the id of the user
    /// @param pos the position to modify
    /// @param gid the gid to place in the position
    /// @spec.requires level must exist, be unpublished, user must be creator,
    ///     pos must be valid, gid must be a valid ground tile
    /// @spec.modifies the world layer of the level in the repository
    /// @spec.effects saves the new level with the updated tile
    /// @return the updated WorldLayer
    /// @throws NoSuchElementException if the level does not exist
    /// @throws IllegalArgumentException if pos or gid is invalid
    /// @throws SecurityException if the user is not the owner
    /// @throws IllegalStateException if the level is already published
    public WorldLayer updateWorldLayerTileForLevel(
            final String levelID,
            final String userID,
            final Position pos,
            final int gid
    ){

        final Optional<Level> levelopt = levelRepository.findById(levelID);

        final Level level = levelopt.orElseThrow(() -> new NoSuchElementException(ERR_LEVEL_NOT_FOUND));
        if (level.isPublished()){
            throw new IllegalStateException("Level already published");
        }
        if (!level.getCreatorSwitchId().equals(userID)) {
            throw new SecurityException("Level not owned by user");
        }
        if(!validateCoordinates(pos)){
          throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX );
        }
        if (!GROUND_GIDS.contains(gid)) {
            throw new IllegalArgumentException("Only ground tiles allowed in world layer");
        }

        // Delete all creator attempts when level is modified - they are no longer valid
        attemptRepository.deleteByUserIdAndLevelId(userID, levelID);

        levelService.needsRecompletionBeforePublish(level, userID);
        final WorldLayer worldLayer = level.getWorldLayer();

        level.setWorldLayer(this.withTileAt(worldLayer,pos, gid));

        levelRepository.save(level);

        return level.getWorldLayer();


    }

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
    public WorldLayer withTileAt(final WorldLayer worldLayer, final Position pos, final int gid) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX );
        }

        final WorldLayer copy = new WorldLayer(worldLayer);
        copy.setTile(pos.getX(), pos.getY(), gid);
        return copy;
    }

    /// Returns a new world layer with the tile at the given position cleared
    /// 
    /// @param worldLayer the world layer
    /// @param pos        the position
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a new WorldLayer equal to worldLayer
    ///               except the tile at pos is set to 0
    /// @throws IllegalArgumentException if pos is out of map boundaries
    public WorldLayer withoutTileAt(final WorldLayer worldLayer, final Position pos) {
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX );
        }

        final WorldLayer copy = new WorldLayer(worldLayer);
        copy.setTile(pos.getX(), pos.getY(), 0);

        return copy;
    }

    /// Clears a tile in the world layer of a specific level.
    /// @param levelId the id of the level
    /// @param dto     a DTO containing the x and y coordinates of the tile
    /// @param userId  the id of the user requesting the operation
    /// @spec.requires levelId, pos, and userId are not null
    /// @spec.modifies the world layer of the specified level in the repository
    /// @spec.effects clears the tile at the coordinates in dto (setting it to 0),
    ///               then saves the updated level
    /// @throws NoSuchElementException if the level does not exist
    /// @throws IllegalArgumentException if the coordinates in dto are invalid
    /// @throws SecurityException if the user is not the creator of the level
    /// @throws IllegalStateException if the level is published
    public WorldLayer clearWorldLayerTileForLevel(final String levelId, final WorldTileDeleteDTO dto, final String userId) {

        final Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new NoSuchElementException(ERR_LEVEL_NOT_FOUND));

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("Not the creator");
        }

        if (level.isPublished()) {
            throw new IllegalStateException("Cannot edit published level");
        }

        final Position pos = new Position(dto.getX(), dto.getY());
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX );
        }


        final WorldLayer current = level.getWorldLayer();

        final WorldLayer updated = withoutTileAt(current, pos);

        // Delete all creator attempts when level is modified - they are no longer valid
        attemptRepository.deleteByUserIdAndLevelId(userId, levelId);

        level.setWorldLayer(updated);
        levelService.needsRecompletionBeforePublish(level, userId);

        levelRepository.save(level);
        return updated;
    }

    /// Applies several tile operations to a level's world layer with one save.
    ///
    /// @param levelId    the id of the level
    /// @param userId     the id of the user requesting the operation
    /// @param operations the ordered tile operations to apply
    /// @return the updated world layer
    /// @throws NoSuchElementException if the level does not exist
    /// @throws IllegalArgumentException if coordinates, gids, or operations are invalid
    /// @throws SecurityException if the user is not the creator of the level
    /// @throws IllegalStateException if the level is published
    public WorldLayer applyWorldLayerBatchForLevel(final String levelId,
                                                   final String userId,
                                                   @Nullable final List<WorldLayerBatchOperationDTO> operations) {
        final Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new NoSuchElementException(ERR_LEVEL_NOT_FOUND));

        if (level.isPublished()) {
            throw new IllegalStateException("Cannot edit published level");
        }

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("Not the creator");
        }

        WorldLayer updated = level.getWorldLayer();
        if (operations != null && !operations.isEmpty()) {
            updated = new WorldLayer(level.getWorldLayer());
            for (final WorldLayerBatchOperationDTO operation : operations) {
                applyWorldLayerOperation(updated, operation);
            }

            attemptRepository.deleteByUserIdAndLevelId(userId, levelId);
            level.setWorldLayer(updated);
            levelService.needsRecompletionBeforePublish(level, userId);
            levelRepository.save(level);
        }

        return updated;
    }

    private void applyWorldLayerOperation(final WorldLayer worldLayer,
                                          final WorldLayerBatchOperationDTO operation) {
        if (operation == null || operation.type() == null) {
            throw new IllegalArgumentException("World layer operation type is required");
        }

        final Position pos = new Position(operation.x(), operation.y());
        if (!validateCoordinates(pos)) {
            throw new IllegalArgumentException(POSITION_OUT_OF_BOUNDS + pos + OUT_OF_BOUNDS_SUFFIX);
        }

        if (UPDATE_OPERATION.equals(operation.type())) {
            setBatchTile(worldLayer, pos, operation.gid());
        } else if (REMOVE_OPERATION.equals(operation.type())) {
            worldLayer.setTile(pos.getX(), pos.getY(), 0);
        } else {
            throw new IllegalArgumentException("Unsupported world layer operation: " + operation.type());
        }
    }

    private static void setBatchTile(final WorldLayer worldLayer, final Position pos, @Nullable final Integer gid) {
        if (gid == null) {
            throw new IllegalArgumentException("Tile gid is required");
        }

        if (!GROUND_GIDS.contains(gid)) {
            throw new IllegalArgumentException("Only ground tiles allowed in world layer");
        }

        worldLayer.setTile(pos.getX(), pos.getY(), gid);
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
    /// @throws NoSuchElementException if the level does not exist
    /// @throws SecurityException if access is not allowed
    public WorldLayer getWorldLayerForLevel(final String levelId, final String userId) {
  
        final Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new NoSuchElementException(ERR_LEVEL_NOT_FOUND));
        
        if (level.isPublished()) {
            throw new IllegalStateException("Level " + levelId + " is already published. Cannot modify the world layer.");
        }

        if (!level.isPublished() && !level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        
        return level.getWorldLayer();
    }
}
