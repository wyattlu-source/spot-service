package com.example.spot.repository;

import com.example.spot.config.MongoConfig;
import com.example.spot.dto.SpotDto;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class SpotRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpotRepository.class);
    private static final String COLLECTION = "spots";

    private static final List<SpotDto> FALLBACK_SPOTS = List.of(
            new SpotDto("11111111-1111-1111-1111-111111111111", "陽明山國家公園", "陽明山國家公園",
                    "台北近郊的山林營地，適合短程露營與自然健行。", 1200,
                    "/images/spot/Yangmingshan_National_Park.jpg", "/images/spot/Yangmingshan_National_Park.jpg"),
            new SpotDto("22222222-2222-2222-2222-222222222222", "日月潭湖畔營地", "日月潭湖畔營地",
                    "湖景第一排，適合親友旅行與放鬆假期。", 1500,
                    "/images/spot/sunmoonlake.jpg", "/images/spot/sunmoonlake.jpg"),
            new SpotDto("33333333-3333-3333-3333-333333333333", "阿里山森林營地", "阿里山森林營地",
                    "高山森林與雲海景觀，適合喜歡清晨日出的旅人。", 1800,
                    "/images/spot/Alishan_National_Scenic_Area.jpg", "/images/spot/Alishan_National_Scenic_Area.jpg"),
            new SpotDto("44444444-4444-4444-4444-444444444444", "清境草原露營區", "清境草原露營區",
                    "開闊草原與涼爽氣候，適合家庭與團體活動。", 2000,
                    "/images/spot/Qingjing_Farm.jpg", "/images/spot/Qingjing_Farm.jpg"),
            new SpotDto("55555555-5555-5555-5555-555555555555", "白沙灣海景營地", "白沙灣海景營地",
                    "靠近海岸的輕鬆營地，適合看夕陽與海邊散步。", 1300,
                    "/images/spot/Bai-Sha_Bay.jpg", "/images/spot/Bai-Sha_Bay.jpg"),
            new SpotDto("66666666-6666-6666-6666-666666666666", "九份山城體驗", "九份山城體驗",
                    "結合山城街景與夜間景觀的特色行程。", 1400,
                    "/images/spot/Jiufen_Old_Street.jpg", "/images/spot/Jiufen_Old_Street.jpg")
    );

    @Inject
    MongoConfig mongoConfig;

    @PostConstruct
    public void seedIfEmpty() {
        if (!mongoConfig.isAvailable()) return;
        try {
            MongoCollection<Document> collection = mongoConfig.getDatabase().getCollection(COLLECTION);
            if (collection.countDocuments() == 0) {
                List<Document> docs = FALLBACK_SPOTS.stream().map(this::toDocument).toList();
                collection.insertMany(docs);
                LOGGER.warn("Seeded " + docs.size() + " spots into MongoDB");
            }
        } catch (Exception e) {
            LOGGER.error("[SPOT-DB] seed failed: " + e.getMessage(), e);
        }
    }

    public List<SpotDto> findAll() {
        if (!mongoConfig.isAvailable()) {
            LOGGER.error("[SPOT-DB] findAll failed - database unavailable");
            return FALLBACK_SPOTS;
        }
        try {
            MongoCollection<Document> collection = mongoConfig.getDatabase().getCollection(COLLECTION);
            List<SpotDto> spots = new ArrayList<>();
            for (Document doc : collection.find()) {
                spots.add(toDto(doc));
            }
            return spots.isEmpty() ? FALLBACK_SPOTS : spots;
        } catch (Exception e) {
            LOGGER.error("[SPOT-DB] findAll query failed, using fallback: " + e.getMessage(), e);
            return FALLBACK_SPOTS;
        }
    }

    public Optional<SpotDto> findById(String spotId) {
        if (!mongoConfig.isAvailable()) {
            LOGGER.error("[SPOT-DB] findById failed - database unavailable, spotId: " + spotId);
            return FALLBACK_SPOTS.stream().filter(s -> s.getSpotId().equals(spotId)).findFirst();
        }
        try {
            MongoCollection<Document> collection = mongoConfig.getDatabase().getCollection(COLLECTION);
            Document doc = collection.find(Filters.eq("spotId", spotId)).first();
            if (doc != null) {
                return Optional.of(toDto(doc));
            }
            return FALLBACK_SPOTS.stream().filter(s -> s.getSpotId().equals(spotId)).findFirst();
        } catch (Exception e) {
            LOGGER.error("[SPOT-DB] findById query failed, spotId=" + spotId + ": " + e.getMessage(), e);
            return FALLBACK_SPOTS.stream().filter(s -> s.getSpotId().equals(spotId)).findFirst();
        }
    }

    private SpotDto toDto(Document doc) {
        return new SpotDto(
                doc.getString("spotId"),
                doc.getString("spotName"),
                doc.getString("name"),
                doc.getString("describe"),
                doc.getInteger("price", 0),
                doc.getString("spotImgUrl"),
                doc.getString("imgUrl")
        );
    }

    private Document toDocument(SpotDto spot) {
        return new Document()
                .append("spotId", spot.getSpotId())
                .append("spotName", spot.getSpotName())
                .append("name", spot.getName())
                .append("describe", spot.getDescribe())
                .append("price", spot.getPrice())
                .append("spotImgUrl", spot.getSpotImgUrl())
                .append("imgUrl", spot.getImgUrl());
    }
}
