package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.RemoveObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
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

/// Test class for ObjectLayerController.
/// Handles testing of adding, removing, and updating objects within level layers.
@WebMvcTest(ObjectLayerController.class)
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
@DisplayName("In the ObjectLayerController class")
public class ObjectLayerControllerTest {

    /// Constant for default level to avoid string literal duplication.
    private static final String LEVEL = "level-1";

    /// Constant for creator used in patch tests.
    private static final String CREATOR = "creator-1";

    /// Constant for default user to avoid string literal duplication.
    private static final String USER = "user123" ;

    /// OAuth2 attribute key.
    private static final String SUB = "sub";

    /// JSON path for type.
    private static final String TYPE = "$.type";

    /// JSON path for content.
    private static final String CONTENT = "$.content";

    /// Common object type string.
    private static final String BOX = "BOX";

    /// Common coin type string.
    private static final String COIN_GOLD = "COIN_GOLD";


    /// MockMvc for simulating HTTP requests.
    @Autowired
    private MockMvc mockMvc;

    /// Mocked service for object layer logic.
    @MockitoBean
    private ObjectLayerService objectLayerService;

    /// Mocked service for level management.
    @MockitoBean
    private LevelService levelService;

    /// Tests for the POST mapping endpoints.
    @Nested
    @DisplayName("POST /levels/{id}/objects")
    class PostMapping {

        /// Tests for the POST mapping endpoints.
        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto")
        void testAddObjectAtSuccess() throws Exception {
            final String levelId = LEVEL;
            AddObjectDto addObjectDto = new AddObjectDto(1, 1, ObjectType.BOX);

            when(objectLayerService.addObjectToLevel(levelId, USER, addObjectDto.x(), addObjectDto.y(), addObjectDto.type()))
                    .thenReturn(null);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
                    .andExpect(jsonPath(TYPE).value(BOX))
                    .andExpect(jsonPath(CONTENT).value("NONE"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        void testAddObjectAtBadRequest() throws Exception {
            final String levelId = LEVEL;
            when(objectLayerService.addObjectToLevel(levelId, USER, 300, 1, ObjectType.BOX))
                    .thenThrow(IllegalArgumentException.class);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
            final String levelId = LEVEL;
            when(objectLayerService.addObjectToLevel(levelId, USER, 1, 1, ObjectType.BOX))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
            final String levelId = LEVEL;
            when(objectLayerService.addObjectToLevel(levelId, USER, 1, 1, ObjectType.BOX))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(post("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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

    /// Tests for the DELETE mapping endpoints.
    @Nested
    @DisplayName("DELETE /levels/{id}/objects")
    class DeleteMapping {

        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto when it exists")
        void testDeleteObject() throws Exception {
            final String levelId = LEVEL;
            RemoveObjectDto removeObjectDto = new RemoveObjectDto(1, 1, ObjectType.BOX);

            when(objectLayerService.removeObjectFromLevel(levelId, USER, removeObjectDto.x(), removeObjectDto.y()))
                    .thenReturn(null);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
                    .andExpect(jsonPath(TYPE).value(BOX))
                    .andExpect(jsonPath(CONTENT).value("NONE"));
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        void testDeleteObjectBadRequest() throws Exception {
            final String levelId = LEVEL;

            when(objectLayerService.removeObjectFromLevel(levelId, USER, 1, 1))
                    .thenThrow(IllegalArgumentException.class);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
            final String levelId = LEVEL;

            when(objectLayerService.removeObjectFromLevel(levelId, USER, 1, 1))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
            final String levelId = LEVEL;

            when(objectLayerService.removeObjectFromLevel(levelId, USER, 1, 1))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(delete("/levels/{id}/objects", levelId)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER)))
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
    /// Tests for GET ObjectLayer endpoints.
    @Nested
    @DisplayName("GET /levels/{id}/objectlayer")
    class GetMappingObjectLayer {

        @Test
        @DisplayName("should return 200 OK and the object layer when it exists")
        void testGetObjectLayerSuccess() throws Exception {
            ObjectLayer objectLayer = new ObjectLayer();

            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenReturn(objectLayer);

            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER))))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.objects").isArray());
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        void testGetObjectLayerLevelNotFound() throws Exception {
            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenThrow(new NoSuchElementException("Level not found."));

            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testGetObjectLayerForbidden() throws Exception {
            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenThrow(SecurityException.class);

            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testGetObjectLayerConflict() throws Exception {
            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenThrow(IllegalStateException.class);

            mockMvc.perform(get("/levels/level-1/objectlayer")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER))))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("GET /levels/{id}/objects/{x}/{y}")
    class GetMappingObjectLayerObjectAt {

        @Test
        @DisplayName("should return 200 OK and the object when it exists")
        void testGetObjectAtSuccess() throws Exception {
            PlacedObject object = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

            when(objectLayerService.getObjectAtForLevel(LEVEL, 1, 2))
                    .thenReturn(object);

            mockMvc.perform(get("/levels/level-1/objects/1/2")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, "User1"))))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath(TYPE).value(BOX))
                    .andExpect(jsonPath(CONTENT).value("COIN_SILVER"));
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        void testGetObjectAtLevelNotFound() throws Exception {

            when(objectLayerService.getObjectAtForLevel("missing-level", 1, 2))
                    .thenThrow(new NoSuchElementException("Level not found."));

            mockMvc.perform(get("/levels/missing-level/objects/1/2")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, "User1"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 404 Not Found if no object exists at that position")
        void testGetObjectAtMissingObject() throws Exception {
            when(objectLayerService.getObjectAtForLevel(LEVEL, 1, 2))
                    .thenThrow(new NoSuchElementException("Object does not exist."));

            mockMvc.perform(get("/levels/level-1/objects/1/2")
                    .with(oauth2Login().attributes(attrs -> attrs.put(SUB, "User1"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        void testGetObjectAtInvalidCoordinates() throws Exception {
            when(objectLayerService.getObjectAtForLevel(LEVEL, -1, 2))
                    .thenThrow(new IllegalArgumentException("Position outside map boundaries."));

            mockMvc.perform(get("/levels/level-1/objects/-1/2")
                    .with(oauth2Login().attributes(attrs -> attrs.put(SUB, "User2"))))
                    .andExpect(status().isBadRequest());
        }
    }
    /// Tests for PATCH endpoints to update object properties.
    @Nested
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y}")
    class PatchMapping {

        @Test
        @DisplayName("should return 200 OK and the updated object when the update succeeds")
        void testUpdateObjectPropertySuccess() throws Exception {
            PlacedObject updatedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenReturn(updatedObject);

            when(objectLayerService.getObjectAtForLevel(LEVEL, 1, 2))
                    .thenReturn(updatedObject);

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, CREATOR)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "newContent": "COIN_GOLD"
                                }
                                """))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath(TYPE).value(BOX))
                    .andExpect(jsonPath(CONTENT).value(COIN_GOLD));
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        void testUpdateObjectPropertyInvalidCoordinates() throws Exception {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    -1,
                    2,
                    COIN_GOLD
            )).thenThrow(new IllegalArgumentException("Position outside map boundaries."));

            mockMvc.perform(patch("/levels/level-1/objects/-1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, CREATOR)))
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

            when(objectLayerService.updateObjectPropertyForLevel(
                LEVEL,
                CREATOR,
                1,
                2,
                "NOT_A_VALID_TYPE"
            )).thenThrow(new IllegalArgumentException("Invalid object content: NOT_A_VALID_TYPE"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, CREATOR)))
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
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new IllegalArgumentException("Invalid content"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, CREATOR)))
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
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    "not-creator-1",
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new SecurityException(""));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, "not-creator-1")))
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

            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new NoSuchElementException("Not found"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, CREATOR)))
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
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new IllegalStateException("Level already published"));

            mockMvc.perform(patch("/levels/level-1/objects/1/2")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, CREATOR)))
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