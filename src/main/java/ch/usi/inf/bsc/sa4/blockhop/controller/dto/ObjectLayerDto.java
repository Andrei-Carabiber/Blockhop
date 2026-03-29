package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import java.util.Map;

// Contains the objects of the object layer
public record ObjectLayerDto(Map<Position, PlacedObject> objects) {

}
