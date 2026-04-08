package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.RemoveObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ObjectLayerController.class)
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
@DisplayName("In the ObjectLayerController class")
public class ObjectLayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ObjectLayerService objectLayerService;

    @MockitoBean
    private LevelService levelService;

    @Nested
    @DisplayName("POST /levels/{id}/objects")
    class PostMapping {

        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto")
        void testAddObjectAtSuccess() throws Exception {
            String levelId = "level-1";
            AddObjectDto addObjectDto = new AddObjectDto(1, 1, ObjectType.BOX);

            Position pos = new Position(addObjectDto.x(), addObjectDto.y());
            PlacedObject placedObject = new PlacedObject(addObjectDto.type(), ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, "user123", pos, placedObject))
                    .thenReturn(null);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "type": "BOX"
                                }
                                """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.x").value(1))
                    .andExpect(jsonPath("$.y").value(1))
                    .andExpect(jsonPath("$.type").value("BOX"))
                    .andExpect(jsonPath("$.content").value("NONE"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        void testAddObjectAtBadRequest() throws Exception {
            String levelId = "level-1";
            Position pos = new Position(300, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, "user123", pos, placedObject))
                    .thenThrow(IllegalArgumentException.class);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 300,
                                  "y": 1,
                                  "type": "BOX"
                                }
                                """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testAddObjectAtForbidden() throws Exception {
            String levelId = "level-1";
            Position pos = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, "user123", pos, placedObject))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "type": "BOX"
                                }
                                """))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published or if an object already exists at pos")
        void testAddObjectAtConflict() throws Exception {
            String levelId = "level-1";
            Position pos = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);

            when(objectLayerService.addObjectToLevel(levelId, "user123", pos, placedObject))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "type": "BOX"
                                }
                                """))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("DELETE /levels/{id}/objects")
    class DeleteMapping {

        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto when it exists")
        void testDeleteObject() throws Exception {
            String levelId = "level-1";
            RemoveObjectDto removeObjectDto = new RemoveObjectDto(1, 1, ObjectType.BOX);

            Position pos = new Position(removeObjectDto.x(), removeObjectDto.y());

            when(objectLayerService.removeObjectFromLevel(levelId, "user123", pos))
                    .thenReturn(null);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "objectType": "BOX"
                                }
                                """))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.x").value(1))
                    .andExpect(jsonPath("$.y").value(1))
                    .andExpect(jsonPath("$.type").value("BOX"))
                    .andExpect(jsonPath("$.content").value("NONE"));
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        void testDeleteObjectBadRequest() throws Exception {
            String levelId = "level-1";
            Position pos = new Position(1, 1);

            when(objectLayerService.removeObjectFromLevel(levelId, "user123", pos))
                    .thenThrow(IllegalArgumentException.class);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "objectType": "BOX"
                                }
                                """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testDeleteObjectForbidden() throws Exception {
            String levelId = "level-1";
            Position pos = new Position(1, 1);

            when(objectLayerService.removeObjectFromLevel(levelId, "user123", pos))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "objectType": "BOX"
                                }
                                """))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testDeleteObjectConflict() throws Exception {
            String levelId = "level-1";
            Position pos = new Position(1, 1);

            when(objectLayerService.removeObjectFromLevel(levelId, "user123", pos))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "x": 1,
                                  "y": 1,
                                  "objectType": "BOX"
                                }
                                """))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("GET /levels/{id}/objectlayer")
    class GetMappingObjectLayer {

        @Test
        @DisplayName("should return 200 OK and the object layer when it exists")
        void testGetObjectLayerSuccess() throws Exception {
            ObjectLayer objectLayer = new ObjectLayer();

            when(objectLayerService.getObjectLayerFromLevel("level-1", "user123"))
                    .thenReturn(objectLayer);

            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123"))))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.objects").isArray());
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        void testGetObjectLayerLevelNotFound() throws Exception {
            when(objectLayerService.getObjectLayerFromLevel("level-1", "user123"))
                    .thenThrow(new NoSuchElementException("Level not found."));

            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testGetObjectLayerForbidden() throws Exception {
            when(objectLayerService.getObjectLayerFromLevel("level-1", "user123"))
                    .thenThrow(SecurityException.class);
            
            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testGetObjectLayerConflict() throws Exception {
            when(objectLayerService.getObjectLayerFromLevel("level-1", "user123"))
                    .thenThrow(IllegalStateException.class);
            
            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "user123"))))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("GET /levels/{id}/objects/{x}/{y}")
    class GetMappingObjectLayerObjectAt {

        @Test
        @DisplayName("should return 200 OK and the object when it exists")
        void testGetObjectAtSuccess() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject object = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

            when(objectLayerService.getObjectAtForLevel("level-1", position))
                    .thenReturn(object);

            mockMvc.perform(get("/levels/level-1/objects/1/2")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.type").value("BOX"))
                    .andExpect(jsonPath("$.content").value("COIN_SILVER"));
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        void testGetObjectAtLevelNotFound() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.getObjectAtForLevel("missing-level", position))
                    .thenThrow(new NoSuchElementException("Level not found."));

            mockMvc.perform(get("/levels/missing-level/objects/1/2")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 404 Not Found if no object exists at that position")
        void testGetObjectAtMissingObject() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.getObjectAtForLevel("level-1", position))
                    .thenThrow(new NoSuchElementException("Object does not exist."));

            mockMvc.perform(get("/levels/level-1/objects/1/2")
                    .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        void testGetObjectAtInvalidCoordinates() throws Exception {
            mockMvc.perform(get("/levels/level-1/objects/-1/2")
                    .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y}")
    class PatchMapping {

        @Test
        @DisplayName("should return 200 OK and the updated object when the update succeeds")
        void testUpdateObjectPropertySuccess() throws Exception {
            Position position = new Position(1, 2);
            PlacedObject updatedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

            when(objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    position,
                    "COIN_GOLD"
            )).thenReturn(null);

            when(objectLayerService.getObjectAtForLevel("level-1", position))
                    .thenReturn(updatedObject);

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.type").value("BOX"))
                    .andExpect(jsonPath("$.content").value("COIN_GOLD"));
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        void testUpdateObjectPropertyInvalidCoordinates() throws Exception {
            mockMvc.perform(patch("/levels/level-1/objects/-1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid object type value")
        void testUpdateObjectPropertyInvalidEnumValue() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.updateObjectPropertyForLevel(
                "level-1",
                "creator-1",
                position,
                "NOT_A_VALID_TYPE"
            )).thenThrow(new IllegalArgumentException("Invalid object content: NOT_A_VALID_TYPE"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "NOT_A_VALID_TYPE"
                                }
                                """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid property update")
        void testUpdateObjectPropertyInvalidPropertyUpdate() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    position,
                    "COIN_GOLD"
            )).thenThrow(new IllegalArgumentException("Invalid content"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the update is not allowed")
        void testUpdateObjectPropertyForbidden() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "not-creator-1",
                    position,
                    "COIN_GOLD"
            )).thenThrow(new SecurityException(""));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "not-creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 404 Not Found if the object or level does not exist")
        void testUpdateObjectPropertyNotFound() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    position,
                    "COIN_GOLD"
            )).thenThrow(new NoSuchElementException("Not found"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testUpdateObjectPropertyAlreadyPublished() throws Exception {
            Position position = new Position(1, 2);

            when(objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    position,
                    "COIN_GOLD"
            )).thenThrow(new IllegalStateException("Level already published"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "creator-1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isConflict());
        }
    }
}