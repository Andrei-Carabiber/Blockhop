/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;


///
/// Configuration class for MongoDB settings.
/// Registers custom converters for reading and writing MongoDB documents.
///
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

                objectsDoc.put(positionKey(entry.getKey()), toDocument(entry.getValue()));
            }

            return new Document("objects", objectsDoc);
        }

        private String positionKey(final Position pos) {
            return pos.getX() + "," + pos.getY();
        }

        private Document toDocument(final PlacedObject obj) {
            return new Document()
                    .append("type", obj.getType().name())
                    .append("content", obj.getContent().name());
        }
    }

    /**
     * Converts MongoDB Document back to an ObjectLayer.
     */
    @ReadingConverter
    static class ObjectLayerReadConverter implements Converter<Document, ObjectLayer> {

        /** Logger used to report malformed entries during deserialization. */
        private static final Logger LOGGER = Logger.getLogger(ObjectLayerReadConverter.class.getName());

        /**
         * @param source
         * @return objects
         */
        @Override
        public ObjectLayer convert(final Document source) {

            final Map<Position, PlacedObject> objects = new ConcurrentHashMap<>();
            final Object objectsRaw = source.get("objects");

            if(objectsRaw instanceof Document objectsDoc){

                for (final Map.Entry<String, Object> entry : objectsDoc.entrySet()) {
                    if (!(entry.getValue() instanceof Document objDoc)) {
                        continue;
                    }
                    try {
                        final Position pos = parsePositionKey(entry.getKey());
                        final ObjectType type = ObjectType.valueOf(objDoc.getString("type"));
                        final ObjectType content = ObjectType.valueOf(objDoc.getString("content"));
                        final PlacedObject placedObject = new PlacedObject(type, content);
                        objects.put(pos, placedObject);
                    } catch (IllegalArgumentException e) {
                        if (LOGGER.isLoggable(java.util.logging.Level.WARNING)) {
                            LOGGER.warning("Skipping malformed ObjectLayer entry '"
                                    + entry.getKey() + "': " + e.getMessage());
                        }
                    }
                }

            }




            return new ObjectLayer(objects);
        }

        private Position parsePositionKey(final String key) {
            final Position result;
            if (key.startsWith("Position{")) {
                final String inner = key.substring(9, key.length() - 1);
                final String[] parts = inner.split(", ");
                final int x = Integer.parseInt(parts[0].substring(2));
                final int y = Integer.parseInt(parts[1].substring(2));
                result = new Position(x, y);
            } else {
                final String[] parts = key.split(",");
                result = new Position(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            }
            return result;
        }
    }
}