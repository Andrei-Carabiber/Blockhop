package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for one object layer operation inside a batch save.
///
/// @param type the operation type, either add, remove, or updateProperty
/// @param x the x coordinate of the object
/// @param y the y coordinate of the object
/// @param objectType the object type used by add operations
/// @param newContent the content value used by updateProperty operations
///
public record ObjectLayerBatchOperationDto(
        @Nullable String type,
        int x,
        int y,
        @Nullable ObjectType objectType,
        @Nullable String newContent
) {
}
