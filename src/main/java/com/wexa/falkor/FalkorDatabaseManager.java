package com.wexa.falkor;

import com.falkordb.Graph;

public class FalkorDatabaseManager {

    private final Graph graph;

    public FalkorDatabaseManager(FalkorClient client) {
        this.graph = client.getGraph();
    }

    public void resetDatabase() {

        graph.deleteGraph();

        System.out.println("Graph deleted.");
    }

    public void createSchema() {

        // FalkorDB is schema-less.
        // Nothing to create.

        System.out.println("Schema ready.");
    }
}