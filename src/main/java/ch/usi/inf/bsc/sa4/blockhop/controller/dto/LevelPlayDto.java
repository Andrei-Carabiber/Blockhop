package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;

public record LevelPlayDto(
        WorldLayer worldLayer,
        ObjectLayer objectLayer,
        ClearConditionDto clearCondition
) {}