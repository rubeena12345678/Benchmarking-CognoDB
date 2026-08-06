package com.wexa.dataset;

import com.wexa.database.CognoDbClient;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;

public class DatasetValidator {

    private final CognoDbClient client;

    public DatasetValidator(CognoDbClient client) {
        this.client = client;
    }

    public void validate() {

        try (Session session = client.getSession()) {

            Record nodeRecord = session.run("""
                    MATCH (n:Person)
                    RETURN count(n) AS count
                    """).single();

            Record relationshipRecord = session.run("""
                    MATCH ()-[r:FRIEND]->()
                    RETURN count(r) AS count
                    """).single();

            System.out.println();
            System.out.println("========== Dataset Validation ==========");
            System.out.println("Nodes         : " + nodeRecord.get("count").asLong());
            System.out.println("Relationships : " + relationshipRecord.get("count").asLong());
            System.out.println("========================================");
        }
    }
}