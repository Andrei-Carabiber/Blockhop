package ch.usi.inf.bsc.sa4.blockhop.configuration;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import org.bson.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Assertions;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

///
/// Tests for the MongoConfiguration class.
///
@ContextConfiguration(classes = MongoConfiguration.class)
@ExtendWith(SpringExtension.class)
@DisplayName("In MongoConfiguration")
class MongoConfigurationTest {
    ///
    /// Constant for the "objects" document key.
    ///
    public static final String OBJECTS = "objects";

    ///
    /// Constant for the "1,2" position key.
    ///
    public static final String KEY_1_2 = "1,2";

    ///
    /// Constant for the "type" document key.
    ///
    public static final String TYPE = "type";

    ///
    /// Constant for the "content" document key.
    ///
    public static final String CONTENT = "content";

    ///
    /// The MongoCustomConversions bean under test.
    ///
    @Autowired
    private MongoCustomConversions conversions;

    @Test
    @DisplayName("conversions bean should be loaded by Spring")
    void shouldLoadBean() {
        Assertions.assertNotNull(conversions);
    }

    ///
    /// Tests for ObjectLayer to Document conversion.
    ///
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

            Assertions.assertNotNull(result);
            Assertions.assertTrue(result.containsKey(OBJECTS));
            Assertions.assertTrue(((Document) result.get(OBJECTS)).isEmpty());
        }

        @Test
        @DisplayName("it should convert objects into Mongo document format")
        void itShouldConvertObjects() {
            final Map<Position, PlacedObject> map = new ConcurrentHashMap<>();
            map.put(new Position(1, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD));
            final ObjectLayer layer = new ObjectLayer(map);
            final MongoConfiguration.ObjectLayerWriteConverter converter =
                    new MongoConfiguration.ObjectLayerWriteConverter();

            final Document result = converter.convert(layer);

            Assertions.assertNotNull(result);
            final Document objects = (Document) result.get(OBJECTS);
            Assertions.assertNotNull(objects);
            final Document stored = (Document) objects.get(KEY_1_2);
            Assertions.assertNotNull(stored);
            Assertions.assertAll(
                    () -> Assertions.assertEquals("BOX", stored.getString(TYPE)),
                    () -> Assertions.assertEquals("COIN_GOLD", stored.getString(CONTENT))
            );
        }
    }

    ///
    /// Tests for Document to ObjectLayer conversion.
    ///
    @Nested
    @DisplayName("when reading an ObjectLayer")
    class WhenReadingObjectLayer {

        @Test
        @DisplayName("it should convert valid document into ObjectLayer")
        void itShouldReadValidDocument() {
            final Document inner = new Document()
                    .append(TYPE, "BOX")
                    .append(CONTENT, "COIN_SILVER");
            final Document source = new Document(OBJECTS, new Document("3,4", inner));
            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            Assertions.assertNotNull(result);
            Assertions.assertEquals(
                    new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    result.getObjectAt(new Position(3, 4)));
        }

        @Test
        @DisplayName("it should read Position toString format keys")
        void itShouldReadPositionStringFormat() {
            final Document inner = new Document()
                    .append(TYPE, "BOX")
                    .append(CONTENT, "COIN_BRONZE");
            final Document source = new Document(OBJECTS, new Document("Position{x=5, y=6}", inner));
            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            Assertions.assertNotNull(result);
            Assertions.assertEquals(
                    new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE),
                    result.getObjectAt(new Position(5, 6)));
        }

        @Test
        @DisplayName("it should return empty layer when objects field is missing")
        void itShouldReturnEmptyLayerWhenObjectsMissing() {
            final Document source = new Document();
            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            Assertions.assertNotNull(result);
            Assertions.assertTrue(result.getObjects().isEmpty());
        }

        @Test
        @DisplayName("it should skip entries whose value is not a document")
        void itShouldSkipNonDocumentEntries() {
            final Document source = new Document(OBJECTS, new Document(KEY_1_2, "invalid"));
            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            Assertions.assertNotNull(result);
            Assertions.assertTrue(result.getObjects().isEmpty());
        }

        @Test
        @DisplayName("it should skip malformed entries")
        void itShouldSkipMalformedEntries() {
            final Document inner = new Document()
                    .append(TYPE, "INVALID")
                    .append(CONTENT, "NONE");
            final Document source = new Document(OBJECTS, new Document(KEY_1_2, inner));
            final MongoConfiguration.ObjectLayerReadConverter converter =
                    new MongoConfiguration.ObjectLayerReadConverter();

            final ObjectLayer result = converter.convert(source);

            Assertions.assertNotNull(result);
            Assertions.assertTrue(result.getObjects().isEmpty());
        }
    }
}