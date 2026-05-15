package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for saving several object layer operations at once.
///
/// @param operations the ordered operations to apply to the object layer
///
public record ObjectLayerBatchUpdateDto(@Nullable List<ObjectLayerBatchOperationDto> operations) {

    public ObjectLayerBatchUpdateDto {
        operations = copyOperations(operations);
    }

    @Override
    public @Nullable List<ObjectLayerBatchOperationDto> operations() {
        return copyOperations(operations);
    }

    private static @Nullable List<ObjectLayerBatchOperationDto> copyOperations(
            @Nullable final Collection<ObjectLayerBatchOperationDto> operations) {
        return operations == null ? null : Collections.unmodifiableList(new ArrayList<>(operations));
    }
}
