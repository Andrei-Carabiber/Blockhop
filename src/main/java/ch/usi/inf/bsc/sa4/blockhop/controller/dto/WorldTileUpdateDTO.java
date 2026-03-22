package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.Position;

public record WorldTileUpdateDTO(
        int gid,
        Position pos
) {

}
