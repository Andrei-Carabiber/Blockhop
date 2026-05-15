package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.List;

///
/// Data Transfer Object for saving several object layer operations at once.
///
/// @param operations the ordered operations to apply to the object layer
///
public record ObjectLayerBatchUpdateDto(List<ObjectLayerBatchOperationDto> operations) {
}
