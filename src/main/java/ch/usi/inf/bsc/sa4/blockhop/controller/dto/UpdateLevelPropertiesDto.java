package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

public record UpdateLevelPropertiesDto(
        String newTitle,
        String newDescription,
        ClearConditionDto newCondition
) {
}