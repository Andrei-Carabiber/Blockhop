package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for one world layer operation inside a batch save.
///
/// @param type the operation type, either update or remove
/// @param x the x coordinate of the tile
/// @param y the y coordinate of the tile
/// @param gid the tile gid used by update operations
///
public record WorldLayerBatchOperationDTO(@Nullable String type, int x, int y, @Nullable Integer gid) {
}
