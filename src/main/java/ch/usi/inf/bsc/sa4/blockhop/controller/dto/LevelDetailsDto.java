package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

public record LevelDetailsDto(
    String id,
    String title,
    String description,
    String creatorId,
    WorldLayer worldLayer,
    ObjectLayer objectLayer,
    int playersPlayed,
    int playersCompleted,
    double clearRate,
    ClearConditionDto clearCondition,
    String thumbnailURL
) {}