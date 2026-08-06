package com.wexa.falkor;

import com.falkordb.Graph;
import com.falkordb.ResultSet;

public class FalkorConnectionTest {

    public static void main(String[] args) {

        FalkorClient client = new FalkorClient();

        try {

            Graph graph = client.getGraph();

            ResultSet result = graph.query("""
                    RETURN 1 AS one, 2 AS two
                    """);

            System.out.println(result);

        } finally {

            client.close();
        }
    }
}