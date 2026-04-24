package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;

/// Data Transfer Object representing a single placed object in the object layer.
///
/// @param x       the x coordinate of the object
/// @param y       the y coordinate of the object
/// @param type    the type of the placed object
/// @param content the content of the placed object (e.g. coin inside a box)
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides object placement data for API responses
///
public record ObjectLayerObjectDto(int x, int y, ObjectType type, ObjectType content) {
}
