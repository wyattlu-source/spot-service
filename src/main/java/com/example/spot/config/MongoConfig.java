package com.example.spot.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class MongoConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(MongoConfig.class);

    @Inject
    AppConfig appConfig;

    private MongoClient client;
    private MongoDatabase database;

    @PostConstruct
    public void init() {
        try {
            client = MongoClients.create(appConfig.mongoUri());
            database = client.getDatabase(appConfig.mongoDatabase());
            LOGGER.info("[MONGODB] connected: " + appConfig.mongoDatabase());
        } catch (Exception e) {
            LOGGER.error("[MONGODB] connection failed: " + e.getMessage(), e);
        }
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public boolean isAvailable() {
        return database != null;
    }

    @PreDestroy
    public void close() {
        if (client != null) {
            client.close();
        }
    }
}
