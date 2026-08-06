package com.wexa.falkor;

import com.falkordb.Driver;
import com.falkordb.FalkorDB;
import com.falkordb.Graph;

public class FalkorClient {

    private final Driver driver;
    private final Graph graph;

    public FalkorClient() {

        driver = FalkorDB.driver("localhost", 6379);
        graph = driver.graph("facebook");

        System.out.println("------------------------------------");
        System.out.println("Connected to FalkorDB");
        System.out.println("------------------------------------");
    }

    public Graph getGraph() {
        return graph;
    }

    public void close() {

        try {
            graph.close();
            driver.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}