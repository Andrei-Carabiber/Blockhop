package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.List;

/// Data Transfer Object containing the objects of the object layer.
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides a list of placed objects for API responses
///
public record ObjectLayerDto(List<ObjectLayerObjectDto> objects) {

}
