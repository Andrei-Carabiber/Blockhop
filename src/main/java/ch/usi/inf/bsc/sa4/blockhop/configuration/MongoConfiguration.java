package ch.usi.inf.bsc.sa4.blockhop.configuration;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import org.bson.Document;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.*;

@Configuration
public class MongoConfiguration {

    /**
     * Registers custom MongoDB converters for ObjectLayer serialization.
     */
    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        final List<Converter<?, ?>> converters = new ArrayList<>();
        converters.add(new ObjectLayerWriteConverter());
        converters.add(new ObjectLayerReadConverter());
        return new MongoCustomConversions(converters);
    }

    /**
     * Converts ObjectLayer → MongoDB Document.
     */
    @WritingConverter
    static class ObjectLayerWriteConverter implements Converter<ObjectLayer, Document> {

        @Override
        public Document convert(final ObjectLayer source) {

            final Document objectsDoc = new Document();

            for (final Map.Entry<Position, PlacedObject> entry : source.getObjects().entrySet()) {

                final Position pos = entry.getKey();
                final PlacedObject obj = entry.getValue();

                final Document objDoc = new Document()
                        .append("type", obj.getType().name())
                        .append("content", obj.getContent().name());

                objectsDoc.put(pos.getX() + "," + pos.getY(), objDoc);
            }

            return new Document("objects", objectsDoc);
        }
    }

    /**
     * Converts MongoDB Document back to an ObjectLayer.
     */
    @ReadingConverter
    static class ObjectLayerReadConverter implements Converter<Document, ObjectLayer> {

        @Override
        public ObjectLayer convert(final Document source) {
            final Map<Position, PlacedObject> objects = new HashMap<>();

            if (source != null) {
                final Object objectsRaw = source.get("objects");

                if (objectsRaw instanceof Document objectsDoc) {
                    for (final Map.Entry<String, Object> entry : objectsDoc.entrySet()) {
                        final Object value = entry.getValue();

                        if (value instanceof Document objDoc) {
                            try {
                                final Position pos = parsePositionKey(entry.getKey());
                                final ObjectType type = ObjectType.valueOf(objDoc.getString("type"));
                                final ObjectType content = ObjectType.valueOf(objDoc.getString("content"));
                                objects.put(pos, new PlacedObject(type, content));
                            } catch (IllegalArgumentException e) {
                                // ignore malformed entry but document intent
                                // optionally log at debug level
                            }
                        }
                    }
                }
            }

            return new ObjectLayer(objects);
        }

        private Position parsePositionKey(final String key) {

            if (key.startsWith("Position{")) {
                final String inner = key.substring(9, key.length() - 1);
                final String[] parts = inner.split(", ");

                final int x = Integer.parseInt(parts[0].substring(2));
                final int y = Integer.parseInt(parts[1].substring(2));

                return new Position(x, y);
            }

            final String[] parts = key.split(",");
            return new Position(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        }
    }
}