package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldLayerDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileUpdateDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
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

@RestController
public class WorldLayerController {

    public final WorldLayerService worldLayerService;

    @Autowired
    public WorldLayerController(WorldLayerService worldLayerService) {
        this.worldLayerService = worldLayerService;

    }

    // Nicolo

    // PATCH
    @PatchMapping("/levels/{id}/world-layer/tile")
    public ResponseEntity<WorldLayerDTO> updateTileInWorldLayer(
            @PathVariable String levelID,
            @RequestBody WorldTileUpdateDTO updateDTO,
            OAuth2AuthenticationToken authentication) {

        WorldLayer worldLayer = worldLayerService.updateWorldLayerTileForLevel(
                levelID,
                authentication.getPrincipal().getName(),
                updateDTO.pos(),
                updateDTO.gid());

        WorldLayerDTO worldLayerDTO = new WorldLayerDTO(worldLayer.getTiles());
        return ResponseEntity.ok(worldLayerDTO);

    }

    // Jana
    @GetMapping("/levels/{id}/world-layer")
    public ResponseEntity<WorldLayerDTO> getWorldLayer(
            @PathVariable String id,
            OAuth2AuthenticationToken authentication) {

        WorldLayer worldLayer = worldLayerService.getWorldLayerForLevel(
                id,
                authentication.getPrincipal().getName());

        WorldLayerDTO dto = new WorldLayerDTO(worldLayer.getTiles());

        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/levels/{id}/world-layer/tile")
    public ResponseEntity<WorldLayerDTO> clearTileInWorldLayer(
            @PathVariable String id,
            @RequestBody Position pos,
            OAuth2AuthenticationToken authentication) {

        worldLayerService.clearWorldLayerTileForLevel(
                id,
                pos,
                authentication.getPrincipal().getName());

        WorldLayer worldLayer = worldLayerService.getWorldLayerForLevel(
                id,
                authentication.getPrincipal().getName());

        WorldLayerDTO dto = new WorldLayerDTO(worldLayer.getTiles());

        return ResponseEntity.ok(dto);
    }
}
