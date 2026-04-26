package ch.usi.inf.bsc.sa4.blockhop.configuration;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import org.bson.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In MongoConfiguration")
class MongoConfigurationTest {

    @Nested
    @DisplayName("when creating Mongo custom conversions")
    class WhenCreatingConversions {

        @Test
        @DisplayName("it should return a non-null conversions bean")
        void itShouldReturnConversionsBean() {
            final MongoConfiguration config = new MongoConfiguration();

            final MongoCustomConversions result = config.mongoCustomConversions();

            assertNotNull(result);
        }
    }

    @Nested
    @DisplayName("when writing an ObjectLayer")
    class WhenWritingObjectLayer {

        @Test
        @DisplayName("it should convert an empty layer")
        void itShouldConvertEmptyLayer() {
            final ObjectLayer layer = new ObjectLayer();

            final MongoConfiguration.ObjectLayerWriteConverter converter =
                    new MongoConfiguration.ObjectLayerWriteConverter();

            final Document result = converter.convert(layer);

            assertNotNull(result);
            assertTrue(result.containsKey("objects"));
            assertTrue(((Document) result.get("objects")).isEmpty());
        }

        @Test
        @DisplayName("it should convert objects into Mongo document format")
        void itShouldConvertObjects() {
            final Map<Position, PlacedObject> map = new ConcurrentHashMap<>();
            map.put(
                    new Position(1, 2),
                    new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
            );

            final ObjectLayer layer = new ObjectLayer(map);

            final MongoConfiguration.ObjectLayerWriteConverter converter =
                    new MongoConfiguration.ObjectLayerWriteConverter();

            final Document result = converter.convert(layer);

            assert result != null;
            assertNotNull(result);
            assertNotNull(result.get("objects"));
            final Document objects = (Document) result.get("objects");
            assertNotNull(objects.get("1,2"));
            final Document stored = (Document) objects.get("1,2");
            assertAll(
                    () -> assertEquals("BOX", stored.getString("type")),
                    () -> assertEquals("COIN_GOLD", stored.getString("content"))
            );
            
        }
    }

    @Nested
    @DisplayName("when reading an ObjectLayer")
    class WhenReadingObjectLayer {

        @Test
        @DisplayName("it should convert valid document into ObjectLayer")
        void itShouldReadValidDocument() {
            final Document inner = new Document()
                    .append("type", "BOX")
                    .append("content", "COIN_SILVER");

            final Document source = new Document(
                    "objects",
                    new Document("3,4", inner)
            );

            MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            assert result != null;
            assertEquals(
                    new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    result.getObjectAt(new Position(3, 4))
            );
        }

        @Test
        @DisplayName("it should read Position toString format keys")
        void itShouldReadPositionStringFormat() {
            final Document inner = new Document()
                    .append("type", "BOX")
                    .append("content", "COIN_BRONZE");

            final Document source = new Document(
                    "objects",
                    new Document("Position{x=5, y=6}", inner)
            );

            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            assert result != null;
            assertEquals(
                    new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE),
                    result.getObjectAt(new Position(5, 6))
            );
        }

        @Test
        @DisplayName("it should return empty layer when objects field is missing")
        void itShouldReturnEmptyLayerWhenObjectsMissing() {
            final Document source = new Document();

            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            assert result != null;
            assertTrue(result.getObjects().isEmpty());
        }

        @Test
        @DisplayName("it should skip entries whose value is not a document")
        void itShouldSkipNonDocumentEntries() {
            final Document source = new Document(
                    "objects",
                    new Document("1,2", "invalid")
            );

            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            assert result != null;
            assertTrue(result.getObjects().isEmpty());
        }

        @Test
        @DisplayName("it should skip malformed entries")
        void itShouldSkipMalformedEntries() {
            final Document inner = new Document()
                    .append("type", "INVALID")
                    .append("content", "NONE");

            final Document source = new Document(
                    "objects",
                    new Document("1,2", inner)
            );

            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            assert result != null;
            assertTrue(result.getObjects().isEmpty());
        }
    }
}