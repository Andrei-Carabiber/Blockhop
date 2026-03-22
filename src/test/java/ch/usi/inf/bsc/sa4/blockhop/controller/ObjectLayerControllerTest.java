package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("In the ObjectLayerController class")
public class ObjectLayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ObjectLayerService objectLayerService;

    @Test
    @DisplayName("GET /levels/{id}/objects/{x}/{y} should return 200 OK and the object when it exists")
    public void testGetObjectAtSuccess() throws Exception {
        Position position = new Position(1, 2);
        PlacedObject object = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenReturn(object);

        mockMvc.perform(get("/levels/level-1/objects/1/2"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.type").value("BOX"))
            .andExpect(jsonPath("$.content").value("COIN_SILVER"));
    }

    @Test
    @DisplayName("GET /levels/{id}/objects/{x}/{y} should return 404 Not Found if the level does not exist")
    public void testGetObjectAtLevelNotFound() throws Exception {
        Position position = new Position(1, 2);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("missing-level", position))
            .thenThrow(new NoSuchElementException("Level not found."));

        mockMvc.perform(get("/levels/missing-level/objects/1/2"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /levels/{id}/objects/{x}/{y} should return 404 Not Found if no object exists at that position")
    public void testGetObjectAtMissingObject() throws Exception {
        Position position = new Position(1, 2);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenThrow(new NoSuchElementException("Object does not exist."));

        mockMvc.perform(get("/levels/level-1/objects/1/2"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /levels/{id}/objects/{x}/{y} should return 400 Bad Request for invalid coordinates")
    public void testGetObjectAtInvalidCoordinates() throws Exception {
        mockMvc.perform(get("/levels/level-1/objects/-1/2"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} should return 200 OK and the updated object when the update succeeds")
    public void testUpdateObjectPropertySuccess() throws Exception {
        Position position = new Position(1, 2);
        PlacedObject updatedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.updateObjectPropertyForLevel(
            "level-1",
            "creator-1",
            position,
            ObjectType.COIN_GOLD
        )).thenReturn(new ObjectLayer(Map.of(position,updatedObject)));

        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenReturn(updatedObject);

        mockMvc.perform(
                patch("/levels/level-1/objects/1/2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                        "userId": "creator-1",
                        "newContent": "COIN_GOLD"
                        }
                        """)
            )
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.type").value("BOX"))
            .andExpect(jsonPath("$.content").value("COIN_GOLD"));
    }

    @Test
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} should return 400 Bad Request for invalid coordinates")
    public void testUpdateObjectPropertyInvalidCoordinates() throws Exception {
        mockMvc.perform(patch("/levels/level-1/objects/-1/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                    "userId": "creator-1",
                    "newContent": "COIN_GOLD"
                    }
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} should return 400 Bad Request for invalid object type value")
    public void testUpdateObjectPropertyInvalidEnumValue() throws Exception {
        Position position = new Position(1, 2);
        PlacedObject currentObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenReturn(currentObject);

        mockMvc.perform(patch("/levels/level-1/objects/1/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                    "userId": "creator-1",
                    "newContent": "NOT_A_VALID_TYPE"
                    }
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} should return 400 Bad Request for invalid property update")
    public void testUpdateObjectPropertyInvalidPropertyUpdate() throws Exception {
        Position position = new Position(1, 2);
        PlacedObject currentObject = new PlacedObject(ObjectType.KEY, ObjectType.NONE);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenReturn(currentObject);
        when(objectLayerService.updateObjectPropertyForLevel(
            "level-1",
            "creator-1",
            position,
            ObjectType.COIN_GOLD
        )).thenThrow(new IllegalArgumentException("Invalid content"));

        mockMvc.perform(patch("/levels/level-1/objects/1/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                    "userId": "creator-1",
                    "newContent": "COIN_GOLD"
                    }
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} should return 403 Forbidden if the update is not allowed")
    public void testUpdateObjectPropertyForbidden() throws Exception {
        Position position = new Position(1, 2);
        PlacedObject currentObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenReturn(currentObject);
        when(objectLayerService.updateObjectPropertyForLevel(
            "level-1",
            "not-creator-1",
            position,
            ObjectType.COIN_GOLD
        )).thenThrow(new SecurityException(""));

        mockMvc.perform(patch("/levels/level-1/objects/1/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                    "userId": "not-creator-1",
                    "newContent": "COIN_GOLD"
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} should return 404 Not Found if the object or level does not exist")
    public void testUpdateObjectPropertyNotFound() throws Exception {
        Position position = new Position(1, 2);

        when(objectLayerService.validateCoordinates(position)).thenReturn(true);
        when(objectLayerService.getObjectAtForLevel("level-1", position))
            .thenThrow(new NoSuchElementException("Not found"));

        mockMvc.perform(patch("/levels/level-1/objects/1/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                    "userId": "creator-1",
                    "newContent": "COIN_GOLD"
                    }
                    """))
            .andExpect(status().isNotFound());
    }
}