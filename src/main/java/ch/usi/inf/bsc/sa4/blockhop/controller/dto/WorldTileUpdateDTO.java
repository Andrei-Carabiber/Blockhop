package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.Position;


/// Data Transfer Object for world layer edits
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides data to edit the world layer
///
public record WorldTileUpdateDTO(
        int gid,
        Position pos
) {

}
