package com.example.spot.config;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AppConfig {
    public String mongoUri() {
        return env("MONGODB_URI",
                "mongodb://wyattlu25_db_user:%21QAZ2wsx@" +
                "ac-llvix9x-shard-00-00.v90cyby.mongodb.net:27017," +
                "ac-llvix9x-shard-00-01.v90cyby.mongodb.net:27017," +
                "ac-llvix9x-shard-00-02.v90cyby.mongodb.net:27017" +
                "/?authSource=admin&replicaSet=atlas-lgdvwi-shard-0&tls=true&appName=Cluster0");
    }

    public String mongoDatabase() {
        return env("MONGODB_DATABASE", "camping");
    }

    private String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
