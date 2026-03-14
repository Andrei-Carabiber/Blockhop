package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;

public record UpdateLevelPropertiesDto(
        String userId,
        String newTitle,
        String newDescription,
        ClearConditionDto newCondition
) {}