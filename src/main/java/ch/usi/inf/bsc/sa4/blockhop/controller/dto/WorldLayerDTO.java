package ch.usi.inf.bsc.sa4.blockhop.controller.dto;


/// Data Transfer Object for world layer information
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides world layer tiles data for API responses
///
public record WorldLayerDTO(
    int[][] tiles
) {


}
