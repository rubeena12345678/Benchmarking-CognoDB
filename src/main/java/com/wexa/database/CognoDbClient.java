package com.wexa.database;

import com.wexa.config.EnvConfig;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;

public class CognoDbClient {

    private final Driver driver;

    public CognoDbClient() {

        driver = GraphDatabase.driver(
                EnvConfig.getUri(),
                AuthTokens.basic(
                        EnvConfig.getUsername(),
                        EnvConfig.getPassword()
                )
        );

        driver.verifyConnectivity();

        System.out.println("------------------------------------");
        System.out.println("Connected to " + EnvConfig.getActiveDatabase());
        System.out.println("------------------------------------");
    }

    public Driver getDriver() {
        return driver;
    }

    public Session getSession() {
        return driver.session();
    }

    public void close() {
        driver.close();
    }
}