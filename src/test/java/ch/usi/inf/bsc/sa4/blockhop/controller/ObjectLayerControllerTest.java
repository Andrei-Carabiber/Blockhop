package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.RemoveObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.OAuth2ClientAutoConfiguration;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
    controllers = ObjectLayerController.class,
    excludeAutoConfiguration = {
        OAuth2ClientWebSecurityAutoConfiguration.class,
        OAuth2ResourceServerAutoConfiguration.class,
        OAuth2ClientAutoConfiguration.class
    })
@Import(MockMvcDefaultsTestConfiguration.class)
@DisplayName("In the ObjectLayerController class")
public class ObjectLayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ObjectLayerService objectLayerService;

    @MockitoBean
    private LevelService levelService;

    @Nested
    @DisplayName("POST /levels/{id}/objects ")
    public class PostMapping {
        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto")
        public void testAddObjectAtSuccess() throws Exception {
            String levelId = "level-1";
            AddObjectDto addObjectDto = new AddObjectDto(1,1,ObjectType.BOX,"user123");

            Position pos = new Position(addObjectDto.x(),addObjectDto.y());
            PlacedObject placedObject = new PlacedObject(addObjectDto.type(),ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, addObjectDto.userId(), pos, placedObject))
                    .thenReturn(new ObjectLayer(Map.of()));

            mockMvc.perform(post("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addObjectDto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.x").value(1))
                    .andExpect(jsonPath("$.y").value(1))
                    .andExpect(jsonPath("$.type").value(ObjectType.BOX.toString()))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        public void testAddObjectAtBadRequest() throws Exception {
            String levelId = "level-1";

            AddObjectDto addObjectDto = new AddObjectDto(300,1,ObjectType.BOX,"user123");

            Position pos = new Position(addObjectDto.x(),addObjectDto.y());
            PlacedObject placedObject = new PlacedObject(addObjectDto.type(),ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, addObjectDto.userId(), pos, placedObject))
                .thenThrow(IllegalArgumentException.class);

            mockMvc.perform(post("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addObjectDto)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        public void testAddObjectAtForbidden() throws Exception {
            String levelId = "level-1";

            AddObjectDto addObjectDto = new AddObjectDto(1,1,ObjectType.BOX,"user123");

            Position pos = new Position(addObjectDto.x(),addObjectDto.y());
            PlacedObject placedObject = new PlacedObject(addObjectDto.type(),ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, addObjectDto.userId(), pos, placedObject))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(post("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addObjectDto)))
                    .andExpect(status().isForbidden());

        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published or if an object already exists at `pos`.")
        public void testAddObjectAtConflict() throws Exception {
            String levelId = "level-1";

            AddObjectDto addObjectDto = new AddObjectDto(1,1,ObjectType.BOX,"user123");

            Position pos = new Position(addObjectDto.x(),addObjectDto.y());
            PlacedObject placedObject = new PlacedObject(addObjectDto.type(),ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, addObjectDto.userId(), pos, placedObject))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(post("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addObjectDto)))
                    .andExpect(status().isConflict());

        }
    }

    @Nested
    @DisplayName("DELETE /levels/{id}/objects ")
    class DeleteMapping {
        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto when it exists")
        public void testDeleteObject() throws Exception {
            String levelId = "level-1";

            RemoveObjectDto removeObjectDto = new RemoveObjectDto(1,1, ObjectType.BOX, "user123");

            Position pos = new Position(removeObjectDto.x(),removeObjectDto.y());

            when(objectLayerService.removeObjectFromLevel(levelId, removeObjectDto.userId(), pos))
                    .thenReturn(new ObjectLayer(Map.of()));

            mockMvc.perform(delete("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(removeObjectDto)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.x").value(1))
                    .andExpect(jsonPath("$.y").value(1))
                    .andExpect(jsonPath("$.type").value("BOX"));
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        public void testDeleteObjectBadRequest() throws Exception {

                String levelId = "level-1";

                RemoveObjectDto removeObjectDto = new RemoveObjectDto(1,1, ObjectType.BOX, "user123");

                Position pos = new Position(removeObjectDto.x(),removeObjectDto.y());

                when(objectLayerService.removeObjectFromLevel(levelId, removeObjectDto.userId(), pos))
                        .thenThrow(IllegalArgumentException.class);

                mockMvc.perform(delete("/levels/level-1/objects")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(removeObjectDto)))
                        .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        public void testDeleteObjectForbidden() throws Exception {

            String levelId = "level-1";

            RemoveObjectDto removeObjectDto = new RemoveObjectDto(1,1, ObjectType.BOX, "user123");

            Position pos = new Position(removeObjectDto.x(),removeObjectDto.y());

            when(objectLayerService.removeObjectFromLevel(levelId, removeObjectDto.userId(), pos))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(delete("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(removeObjectDto)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        public void testDeleteObjectConflict() throws Exception {

            String levelId = "level-1";

            RemoveObjectDto removeObjectDto = new RemoveObjectDto(1,1, ObjectType.BOX, "user123");

            Position pos = new Position(removeObjectDto.x(),removeObjectDto.y());

            when(objectLayerService.removeObjectFromLevel(levelId, removeObjectDto.userId(), pos))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(delete("/levels/level-1/objects")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(removeObjectDto)))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("GET /levels/{id}/objects/{x}/{y} ")
    public class GetMapping {


        @Test
        @DisplayName("should return 200 OK and the object when it exists")
        public void testGetObjectAtSuccess() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject object = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

            when(objectLayerService.getObjectAtForLevel("level-1", position))
                .thenReturn(object);

            mockMvc.perform(get("/levels/level-1/objects/1/2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.type").value("BOX"))
                .andExpect(jsonPath("$.content").value("COIN_SILVER"));
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        public void testGetObjectAtLevelNotFound() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.getObjectAtForLevel("missing-level", position))
                .thenThrow(new NoSuchElementException("Level not found."));

            mockMvc.perform(get("/levels/missing-level/objects/1/2"))
                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 404 Not Found if no object exists at that position")
        public void testGetObjectAtMissingObject() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.getObjectAtForLevel("level-1", position))
                .thenThrow(new NoSuchElementException("Object does not exist."));

            mockMvc.perform(get("/levels/level-1/objects/1/2"))
                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        public void testGetObjectAtInvalidCoordinates() throws Exception {
            mockMvc.perform(get("/levels/level-1/objects/-1/2"))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y} ")
    public class PatchMapping {

        @Test
        @DisplayName("should return 200 OK and the updated object when the update succeeds")
        public void testUpdateObjectPropertySuccess() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject updatedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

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
        @DisplayName("should return 400 Bad Request for invalid coordinates")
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
        @DisplayName("should return 400 Bad Request for invalid object type value")
        public void testUpdateObjectPropertyInvalidEnumValue() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject currentObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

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
        @DisplayName("should return 400 Bad Request for invalid property update")
        public void testUpdateObjectPropertyInvalidPropertyUpdate() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject currentObject = new PlacedObject(ObjectType.KEY, ObjectType.NONE);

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
        @DisplayName("should return 403 Forbidden if the update is not allowed")
        public void testUpdateObjectPropertyForbidden() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject currentObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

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
        @DisplayName("should return 404 Not Found if the object or level does not exist")
        public void testUpdateObjectPropertyNotFound() throws Exception {
            Position position = new Position(1, 2);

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

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        public void testUpdateObjectPropertyAlreadyPublished() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.getObjectAtForLevel("level-1", position))
                    .thenThrow(new IllegalStateException("Level already published"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                        {
                        "userId": "creator-1",
                        "newContent": "COIN_GOLD"
                        }
                        """))
                    .andExpect(status().isConflict());
        }
    }
}