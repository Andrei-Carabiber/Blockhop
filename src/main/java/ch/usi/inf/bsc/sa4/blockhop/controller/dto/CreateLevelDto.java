package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

public record CreateLevelDto(
    String title,
    String creatorId,
    String description,
    WorldLayer worldLayer,
    ObjectLayer objectLayer,
    ClearConditionDto clearCondition
) {}