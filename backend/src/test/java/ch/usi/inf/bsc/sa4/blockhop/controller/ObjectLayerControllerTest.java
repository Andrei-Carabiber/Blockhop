package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AddObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.RemoveObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.ObjectLayerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.EntityExchangeResult;

import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// Test class for ObjectLayerController.
/// Handles testing of adding, removing, and updating objects within level layers.
@WebMvcTest(ObjectLayerController.class)
@Import({SecurityConfiguration.class, RestTestClientDefaultsTestConfiguration.class})
@DisplayName("In the ObjectLayerController class")
public class ObjectLayerControllerTest {

    /// Constant for default level to avoid string literal duplication.
    private static final String LEVEL = "level-1";

    /// Constant for creator used in patch tests.
    private static final String CREATOR = "creator-1";

    /// Constant for default user to avoid string literal duplication.
    private static final String USER = "user123";

    /// JSON path for type.
    private static final String TYPE = "$.type";

    /// JSON path for content.
    private static final String CONTENT = "$.content";

    /// Common object type string.
    private static final String BOX = "BOX";

    /// Common coin type string.
    private static final String COIN_GOLD = "COIN_GOLD";

    /// Common empty content string.
    private static final String NONE = "NONE";

    /// User used by read-only object lookup tests.
    private static final String USER1 = "User1";

    /// User used by invalid read-only object lookup tests.
    private static final String USER2 = "User2";

    /// User that is not allowed to update the level.
    private static final String NOT_CREATOR = "not-creator-1";

    /// Base URL for object layer operations on level "level-1".
    private static final String OBJECT_LAYER = "/levels/level-1/objectlayer";

    /// URL targeting a specific object at position (1, 2) in level "level-1".
    private static final String OBJECTS = "/levels/level-1/objects/1/2";

    /// URL template for object operations on a level identified by {id}.
    private static final String LEVEL_OBJECT = "/levels/{id}/objects";

    /// URL template for object layer batch operations.
    private static final String LEVEL_OBJECT_BATCH = "/levels/{id}/objects/batch";

    /// URL for a missing object's coordinates.
    private static final String MISSING_OBJECTS = "/levels/missing-level/objects/1/2";

    /// URL for invalid object coordinates.
    private static final String INVALID_OBJECTS = "/levels/level-1/objects/-1/2";

    /// Request body for adding a box object.
    private static final String ADD_BOX_BODY = """
                            {
                              "x": 1,
                              "y": 1,
                              "type": "BOX"
                            }
                            """;

    /// Request body for adding a box object outside the valid map.
    private static final String ADD_INVALID_BOX_BODY = """
                            {
                              "x": 300,
                              "y": 1,
                              "type": "BOX"
                            }
                            """;

    /// Request body for removing a box object.
    private static final String REMOVE_BOX_BODY = """
                            {
                              "x": 1,
                              "y": 1,
                              "objectType": "BOX"
                            }
                            """;

    /// Request body for placing a gold coin object in the object layer.
    private static final String COIN_GOLD_BODY = """
                            {
                              "newContent": "COIN_GOLD"
                            }
                            """;

    /// Request body for saving object changes in one batch.
    private static final String OBJECT_BATCH_BODY = """
                            {
                              "operations": [
                                { "type": "add", "x": 1, "y": 1, "objectType": "BOX" },
                                { "type": "updateProperty", "x": 1, "y": 1, "newContent": "COIN_GOLD" },
                                { "type": "remove", "x": 2, "y": 1, "objectType": "DECORATION" }
                              ]
                            }
                            """;

    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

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

        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto")
        void testAddObjectAtSuccess() {
            final String levelId = LEVEL;
            final AddObjectDto addObjectDto = new AddObjectDto(1, 1, ObjectType.BOX);

            when(objectLayerService.addObjectToLevel(
                    levelId,
                    USER,
                    addObjectDto.x(),
                    addObjectDto.y(),
                    addObjectDto.type()))
                    .thenReturn(null);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .post().uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ADD_BOX_BODY)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath("$.x").isEqualTo(1)
                    .jsonPath("$.y").isEqualTo(1)
                    .jsonPath(TYPE).isEqualTo(BOX)
                    .jsonPath(CONTENT).isEqualTo(NONE)
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody())
            );
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        void testAddObjectAtBadRequest() {
            final String levelId = LEVEL;
            when(objectLayerService.addObjectToLevel(levelId, USER, 300, 1, ObjectType.BOX))
                    .thenThrow(IllegalArgumentException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .post().uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ADD_INVALID_BOX_BODY)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testAddObjectAtForbidden() {
            final String levelId = LEVEL;
            when(objectLayerService.addObjectToLevel(levelId, USER, 1, 1, ObjectType.BOX))
                    .thenThrow(SecurityException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .post().uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ADD_BOX_BODY)
                    .exchange()
                    .expectStatus().isForbidden()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is locked or the object already exists")
        void testAddObjectAtConflict() {
            final String levelId = LEVEL;
            when(objectLayerService.addObjectToLevel(levelId, USER, 1, 1, ObjectType.BOX))
                    .thenThrow(IllegalStateException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .post().uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ADD_BOX_BODY)
                    .exchange()
                    .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }

    /// Tests for the DELETE mapping endpoints.
    @Nested
    @DisplayName("DELETE /levels/{id}/objects")
    class DeleteMapping {

        @Test
        @DisplayName("should return 200 OK and the object data wrapped into an ObjectLayerObjectDto when it exists")
        void testDeleteObject() {
            final String levelId = LEVEL;
            final RemoveObjectDto removeObjectDto = new RemoveObjectDto(1, 1, ObjectType.BOX);

            when(objectLayerService.removeObjectFromLevel(levelId, USER, removeObjectDto.x(), removeObjectDto.y()))
                    .thenReturn(null);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .method(HttpMethod.DELETE).uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(REMOVE_BOX_BODY)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath("$.x").isEqualTo(1)
                    .jsonPath("$.y").isEqualTo(1)
                    .jsonPath(TYPE).isEqualTo(BOX)
                    .jsonPath(CONTENT).isEqualTo(NONE)
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody())
            );
        }

        @Test
        @DisplayName("should return 400 Bad Request if the coordinates are invalid")
        void testDeleteObjectBadRequest() {
            final String levelId = LEVEL;

            when(objectLayerService.removeObjectFromLevel(levelId, USER, 1, 1))
                    .thenThrow(IllegalArgumentException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .method(HttpMethod.DELETE).uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(REMOVE_BOX_BODY)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testDeleteObjectForbidden() {
            final String levelId = LEVEL;

            when(objectLayerService.removeObjectFromLevel(levelId, USER, 1, 1))
                    .thenThrow(SecurityException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .method(HttpMethod.DELETE).uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(REMOVE_BOX_BODY)
                    .exchange()
                    .expectStatus().isForbidden()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testDeleteObjectConflict() {
            final String levelId = LEVEL;

            when(objectLayerService.removeObjectFromLevel(levelId, USER, 1, 1))
                    .thenThrow(IllegalStateException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .method(HttpMethod.DELETE).uri(LEVEL_OBJECT, levelId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(REMOVE_BOX_BODY)
                    .exchange()
                    .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }

    /// Tests for applying object layer changes in one request.
    @Nested
    @DisplayName("PATCH /levels/{id}/objects/batch")
    class BatchPatchMapping {

        @Test
        @DisplayName("should return 204 No Content when the batch is saved")
        void testPatchObjectLayerBatch() {
            when(objectLayerService.applyObjectLayerBatchForLevel(eq(LEVEL), eq(USER), any()))
                    .thenReturn(new ObjectLayer());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .patch().uri(LEVEL_OBJECT_BATCH, LEVEL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(OBJECT_BATCH_BODY)
                    .exchange()
                    .expectStatus().isNoContent()
                    .expectBody()
                    .returnResult();

            verify(objectLayerService).applyObjectLayerBatchForLevel(eq(LEVEL), eq(USER), any());
            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NO_CONTENT, result.getStatus())
            );
        }
    }

    /// Tests for GET ObjectLayer endpoints.
    @Nested
    @DisplayName("GET /levels/{id}/objectlayer")
    class GetMappingObjectLayer {

        @Test
        @DisplayName("should return 200 OK and the object layer when it exists")
        void testGetObjectLayerSuccess() {
            final ObjectLayer objectLayer = new ObjectLayer();

            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenReturn(objectLayer);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .get().uri(OBJECT_LAYER)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath("$.objects").isArray()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody())
            );
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        void testGetObjectLayerLevelNotFound() {
            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenThrow(new NoSuchElementException("Level not found."));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .get().uri(OBJECT_LAYER)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 403 Forbidden if the user is not the creator of the level")
        void testGetObjectLayerForbidden() {
            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenThrow(SecurityException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .get().uri(OBJECT_LAYER)
                    .exchange()
                    .expectStatus().isForbidden()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testGetObjectLayerConflict() {
            when(objectLayerService.getObjectLayerFromLevel(LEVEL, USER))
                    .thenThrow(IllegalStateException.class);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER)
                    .get().uri(OBJECT_LAYER)
                    .exchange()
                    .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }

    /// Tests for the GET /levels/{id}/objects/{x}/{y} endpoint.
    @Nested
    @DisplayName("GET /levels/{id}/objects/{x}/{y}")
    class GetMappingObjectLayerObjectAt {

        @Test
        @DisplayName("should return 200 OK and the object when it exists")
        void testGetObjectAtSuccess() {
            final PlacedObject object = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

            when(objectLayerService.getObjectAtForLevel(LEVEL, 1, 2))
                    .thenReturn(object);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(OBJECTS)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath(TYPE).isEqualTo(BOX)
                    .jsonPath(CONTENT).isEqualTo("COIN_SILVER")
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody())
            );
        }

        @Test
        @DisplayName("should return 404 Not Found if the level does not exist")
        void testGetObjectAtLevelNotFound() {
            when(objectLayerService.getObjectAtForLevel("missing-level", 1, 2))
                    .thenThrow(new NoSuchElementException("Level not found."));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(MISSING_OBJECTS)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 404 Not Found if no object exists at that position")
        void testGetObjectAtMissingObject() {
            when(objectLayerService.getObjectAtForLevel(LEVEL, 1, 2))
                    .thenThrow(new NoSuchElementException("Object does not exist."));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(OBJECTS)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        void testGetObjectAtInvalidCoordinates() {
            when(objectLayerService.getObjectAtForLevel(LEVEL, -1, 2))
                    .thenThrow(new IllegalArgumentException("Position outside map boundaries."));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .get().uri(INVALID_OBJECTS)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }
    }

    /// Tests for PATCH endpoints to update object properties.
    @Nested
    @DisplayName("PATCH /levels/{id}/objects/{x}/{y}")
    class PatchMapping {

        @Test
        @DisplayName("should return 200 OK and the updated object when the update succeeds")
        void testUpdateObjectPropertySuccess() {
            final PlacedObject updatedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenReturn(updatedObject);

            when(objectLayerService.getObjectAtForLevel(LEVEL, 1, 2))
                    .thenReturn(updatedObject);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(CREATOR)
                    .patch().uri(OBJECTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(COIN_GOLD_BODY)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody()
                    .jsonPath(TYPE).isEqualTo(BOX)
                    .jsonPath(CONTENT).isEqualTo(COIN_GOLD)
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody())
            );
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid coordinates")
        void testUpdateObjectPropertyInvalidCoordinates() {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    -1,
                    2,
                    COIN_GOLD
            )).thenThrow(new IllegalArgumentException("Position outside map boundaries."));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(CREATOR)
                    .patch().uri("/levels/level-1/objects/-1/2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(COIN_GOLD_BODY)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid object type value")
        void testUpdateObjectPropertyInvalidEnumValue() {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    "NOT_A_VALID_TYPE"
            )).thenThrow(new IllegalArgumentException("Invalid object content: NOT_A_VALID_TYPE"));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(CREATOR)
                    .patch().uri(OBJECTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("""
                        {
                          "newContent": "NOT_A_VALID_TYPE"
                        }
                        """)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 400 Bad Request for invalid property update")
        void testUpdateObjectPropertyInvalidPropertyUpdate() {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new IllegalArgumentException("Invalid content"));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(CREATOR)
                    .patch().uri(OBJECTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(COIN_GOLD_BODY)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 403 Forbidden if the update is not allowed")
        void testUpdateObjectPropertyForbidden() {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    NOT_CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new SecurityException(""));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(NOT_CREATOR)
                    .patch().uri(OBJECTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(COIN_GOLD_BODY)
                    .exchange()
                    .expectStatus().isForbidden()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 404 Not Found if the object or level does not exist")
        void testUpdateObjectPropertyNotFound() {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new NoSuchElementException("Not found"));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(CREATOR)
                    .patch().uri(OBJECTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(COIN_GOLD_BODY)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("should return 409 Conflict if the level is already published")
        void testUpdateObjectPropertyAlreadyPublished() {
            when(objectLayerService.updateObjectPropertyForLevel(
                    LEVEL,
                    CREATOR,
                    1,
                    2,
                    COIN_GOLD
            )).thenThrow(new IllegalStateException("Level already published"));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(CREATOR)
                    .patch().uri(OBJECTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(COIN_GOLD_BODY)
                    .exchange()
                    .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }
}