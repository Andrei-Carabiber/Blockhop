package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

public record CreateLevelDto(
    String id,
    String title,
    String description,
    boolean published,
    WorldLayer worldLayer,
    ObjectLayer objectLayer,
    ClearConditionDto clearCondition
) {}