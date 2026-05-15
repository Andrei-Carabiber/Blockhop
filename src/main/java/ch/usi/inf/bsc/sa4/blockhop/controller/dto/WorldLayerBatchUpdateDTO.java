package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for saving several world layer operations at once.
///
/// @param operations the ordered operations to apply to the world layer
///
public record WorldLayerBatchUpdateDTO(@Nullable List<WorldLayerBatchOperationDTO> operations) {

    public WorldLayerBatchUpdateDTO {
        operations = copyOperations(operations);
    }

    @Override
    public @Nullable List<WorldLayerBatchOperationDTO> operations() {
        return copyOperations(operations);
    }

    private static @Nullable List<WorldLayerBatchOperationDTO> copyOperations(
            @Nullable final Collection<WorldLayerBatchOperationDTO> operations) {
        return operations == null ? null : Collections.unmodifiableList(new ArrayList<>(operations));
    }
}
