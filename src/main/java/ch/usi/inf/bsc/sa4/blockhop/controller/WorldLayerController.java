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

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldLayerBatchUpdateDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldLayerDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileDeleteDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileUpdateDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.WorldLayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

///
/// REST controller for managing the world layer of a level.
///
@RestController
public class WorldLayerController {

        /// The service used to manage world layer operations.
        private final WorldLayerService worldLayerService;

        ///
        /// Constructs a new WorldLayerController with the given WorldLayerService.
        ///
        /// @param worldLayerService the service used to manage world layer operations.
        ///
        @Autowired
        public WorldLayerController(final WorldLayerService worldLayerService) {
                this.worldLayerService = worldLayerService;
        }

        ///
        /// Updates the worldLayer of an existing unpublished level.
        ///
        /// @param levelId        the unique ID of the level to update
        /// @param updateDTO      a `WorldTileUpdateDTO` containing
        /// @param authentication the authentication token to retrieve the user id
        /// @return 200 OK with the updated' WorldLayerDTO',
        ///         403 Forbidden, 404 Not Found, or 409 Conflict
        ///
        @PatchMapping("/levels/{id}/world-layer/tile")
        public ResponseEntity<WorldLayerDTO> updateTileInWorldLayer(
                @PathVariable("id") final String levelId,
                @RequestBody final WorldTileUpdateDTO updateDTO,
                final OAuth2AuthenticationToken authentication) {

                final WorldLayer worldLayer = worldLayerService.updateWorldLayerTileForLevel(
                        levelId,
                        authentication.getPrincipal().getName(),
                        updateDTO.pos(),
                        updateDTO.gid());

                final WorldLayerDTO worldLayerDTO = new WorldLayerDTO(worldLayer.getTiles());
                return ResponseEntity.ok(worldLayerDTO);
        }

        ///
        /// Applies several world layer changes to an existing unpublished level.
        ///
        /// @param levelId        the unique ID of the level to update
        /// @param updateDTO      the ordered world layer operations to apply
        /// @param authentication the authentication token to retrieve the user id
        /// @return 204 No Content when the batch is saved
        ///
        @PatchMapping("/levels/{id}/world-layer/batch")
        public ResponseEntity<Void> updateWorldLayerBatch(
                @PathVariable("id") final String levelId,
                @RequestBody final WorldLayerBatchUpdateDTO updateDTO,
                final OAuth2AuthenticationToken authentication) {

                worldLayerService.applyWorldLayerBatchForLevel(
                        levelId,
                        authentication.getPrincipal().getName(),
                        updateDTO.operations());

                return ResponseEntity.noContent().build();
        }

        ///
        /// Retrieves the world layer of a level.
        ///
        /// @param levelId        the unique ID of the level
        /// @param authentication the authentication token
        ///                       used to identify the requesting user
        /// @return 200 OK with the `WorldLayerDTO`,
        ///         403 Forbidden, or 404 Not Found
        ///
        @GetMapping("/levels/{id}/world-layer")
        public ResponseEntity<WorldLayerDTO> getWorldLayer(
                @PathVariable("id") final String levelId,
                final OAuth2AuthenticationToken authentication) {

                final WorldLayer worldLayer = worldLayerService.getWorldLayerForLevel(
                        levelId,
                        authentication.getPrincipal().getName());

                final WorldLayerDTO dto = new WorldLayerDTO(worldLayer.getTiles());
                return ResponseEntity.ok(dto);
        }

        ///
        /// Clears a tile in the world layer of an existing unpublished level.
        ///
        /// @param levelId        the unique ID of the level
        /// @param dto            the coordinates of the tile to delete
        /// @param authentication the authentication token
        ///                       used to identify the requesting user
        /// @return 200 OK with the updated  'WorldLayerDTO',
        ///         400 Bad Request, 403 Forbidden,
        ///         404 Not Found, or 409 Conflict
        ///
        @DeleteMapping("/levels/{id}/world-layer/tile")
        public ResponseEntity<WorldLayerDTO> clearTileInWorldLayer(
                @PathVariable("id") final String levelId,
                @RequestBody final WorldTileDeleteDTO dto,
                final OAuth2AuthenticationToken authentication) {

                final String username = authentication.getPrincipal().getName();

                final WorldLayer worldLayer = worldLayerService.clearWorldLayerTileForLevel(
                        levelId,
                        dto,
                        username);

                final WorldLayerDTO worldLayerDTO = new WorldLayerDTO(worldLayer.getTiles());
                return ResponseEntity.ok(worldLayerDTO);
        }
}
