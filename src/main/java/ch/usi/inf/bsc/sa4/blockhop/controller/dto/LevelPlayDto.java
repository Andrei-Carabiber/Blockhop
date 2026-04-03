package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

public record LevelPlayDto(
        WorldLayer worldLayer,
        ObjectLayerDto objectLayer,
        ClearConditionDto clearCondition
) {}