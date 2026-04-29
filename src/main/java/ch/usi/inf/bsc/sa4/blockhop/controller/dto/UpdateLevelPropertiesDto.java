package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import com.mongodb.lang.Nullable;

public record UpdateLevelPropertiesDto(
        String newTitle,
        String newDescription,
        ClearConditionDto newCondition,
        @Nullable String theme
) {
}