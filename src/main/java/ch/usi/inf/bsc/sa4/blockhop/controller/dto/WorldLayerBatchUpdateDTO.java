package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.List;

import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for saving several world layer operations at once.
///
/// @param operations the ordered operations to apply to the world layer
///
public record WorldLayerBatchUpdateDTO(@Nullable List<WorldLayerBatchOperationDTO> operations) {
}
