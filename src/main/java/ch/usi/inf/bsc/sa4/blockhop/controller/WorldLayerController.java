package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileUpdateDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.WorldLayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WorldLayerController {

    public final WorldLayerService worldLayerService;
    public final LevelService levelService;

    @Autowired
    public WorldLayerController(WorldLayerService worldLayerService, LevelService levelService){
        this.worldLayerService = worldLayerService;
        this.levelService = levelService;
    }


    // Nicolo


    // PATCH
    @PatchMapping("/levels/{id}/world-layer/tile")
    public ResponseEntity<WorldLayerDTO> updateTileInWorldLayer(
            @PathVariable String levelID,
            @RequestBody WorldTileUpdateDTO updateDTO,
            OAuth2AuthenticationToken authentication
    ){






    }



    // Jana
}
