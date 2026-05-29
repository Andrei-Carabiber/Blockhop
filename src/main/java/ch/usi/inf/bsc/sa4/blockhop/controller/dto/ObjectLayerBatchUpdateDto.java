/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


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
