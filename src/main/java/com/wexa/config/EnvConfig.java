package com.wexa.config;

import io.github.cdimascio.dotenv.Dotenv;

public class EnvConfig {

    private static final Dotenv dotenv = Dotenv.load();

    private static final String ACTIVE_DATABASE =
            dotenv.get("ACTIVE_DATABASE", "COGNODB");

    public static String getUri() {

        switch (ACTIVE_DATABASE.toUpperCase()) {

            case "NEO4J":
                return dotenv.get("NEO4J_URI");

            case "MEMGRAPH":
                return dotenv.get("MEMGRAPH_URI");

            default:
                return dotenv.get("COGNODB_URI");
        }
    }

    public static String getUsername() {

        switch (ACTIVE_DATABASE.toUpperCase()) {

            case "NEO4J":
                return dotenv.get("NEO4J_USERNAME");

            case "MEMGRAPH":
                return dotenv.get("MEMGRAPH_USERNAME");

            default:
                return dotenv.get("COGNODB_USERNAME");
        }
    }

    public static String getPassword() {

        switch (ACTIVE_DATABASE.toUpperCase()) {

            case "NEO4J":
                return dotenv.get("NEO4J_PASSWORD");

            case "MEMGRAPH":
                return dotenv.get("MEMGRAPH_PASSWORD");

            default:
                return dotenv.get("COGNODB_PASSWORD");
        }
    }

    public static String getActiveDatabase() {
        return ACTIVE_DATABASE;
    }
}