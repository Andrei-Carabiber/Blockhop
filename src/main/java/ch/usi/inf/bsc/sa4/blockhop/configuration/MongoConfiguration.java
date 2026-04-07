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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class MongoConfiguration {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        List<Converter<?, ?>> converters = new ArrayList<>();
        converters.add(new ObjectLayerWriteConverter());
        converters.add(new ObjectLayerReadConverter());
        return new MongoCustomConversions(converters);
    }

    ///
    /// Converts an ObjectLayer to a MongoDB Document.
    /// Stores objects as a map with "x,y" string keys to avoid MongoDB's
    /// restriction on complex object keys.
    ///
    @WritingConverter
    static class ObjectLayerWriteConverter implements Converter<ObjectLayer, Document> {
        @Override
        public Document convert(ObjectLayer source) {
            Document objectsDoc = new Document();
            for (Map.Entry<Position, PlacedObject> entry : source.getObjects().entrySet()) {
                Position pos = entry.getKey();
                PlacedObject obj = entry.getValue();
                Document objDoc = new Document()
                        .append("type", obj.getType().name())
                        .append("content", obj.getContent().name());
                objectsDoc.put(pos.getX() + "," + pos.getY(), objDoc);
            }
            return new Document("objects", objectsDoc);
        }
    }

    ///
    /// Converts a MongoDB Document back to an ObjectLayer.
    /// Handles both "x,y" keys (from ObjectLayerWriteConverter)
    /// and legacy "Position{x=N, y=M}" keys (from Spring Data default mapping).
    ///
    @ReadingConverter
    static class ObjectLayerReadConverter implements Converter<Document, ObjectLayer> {
        @Override
        public ObjectLayer convert(Document source) {
            Map<Position, PlacedObject> objects = new HashMap<>();
            if (source == null) return new ObjectLayer(objects);
            Object objectsRaw = source.get("objects");
            if (objectsRaw instanceof Document objectsDoc) {
                for (Map.Entry<String, Object> entry : objectsDoc.entrySet()) {
                    try {
                        Position pos = parsePositionKey(entry.getKey());
                        if (!(entry.getValue() instanceof Document objDoc)) continue;
                        ObjectType type = ObjectType.valueOf(objDoc.getString("type"));
                        ObjectType content = ObjectType.valueOf(objDoc.getString("content"));
                        objects.put(pos, new PlacedObject(type, content));
                    } catch (Exception ignored) {
                    }
                }
            }
            return new ObjectLayer(objects);
        }

        private Position parsePositionKey(String key) {
            if (key.startsWith("Position{")) {
                String inner = key.substring(9, key.length() - 1);
                String[] parts = inner.split(", ");
                int x = Integer.parseInt(parts[0].substring(2));
                int y = Integer.parseInt(parts[1].substring(2));
                return new Position(x, y);
            }
            String[] parts = key.split(",");
            return new Position(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        }
    }
}
