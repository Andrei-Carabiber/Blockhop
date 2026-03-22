package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;

public record RemoveObjectDto(int x, int y, ObjectType objectType, String userId) {
}
