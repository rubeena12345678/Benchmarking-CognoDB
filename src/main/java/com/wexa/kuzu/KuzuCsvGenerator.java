package com.wexa.kuzu;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;

import java.io.BufferedWriter;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class KuzuCsvGenerator {

    public static void generate(String facebookDataset) throws Exception {

        Set<Integer> persons = new HashSet<>();

        Path personsCsv = Path.of("kuzu-data", "persons.csv");
        Path friendsCsv = Path.of("kuzu-data", "friends.csv");

        try (
                CSVParser parser = CSVFormat.DEFAULT
                        .builder()
                        .setDelimiter(' ')
                        .build()
                        .parse(new FileReader(facebookDataset));

                BufferedWriter friendsWriter =
                        Files.newBufferedWriter(friendsCsv)
        ) {

            for (var record : parser) {

                int from = Integer.parseInt(record.get(0));
                int to = Integer.parseInt(record.get(1));

                persons.add(from);
                persons.add(to);

                friendsWriter.write(from + "," + to);
                friendsWriter.newLine();
            }
        }

        try (BufferedWriter personsWriter =
                     Files.newBufferedWriter(personsCsv)) {

            for (Integer id : persons) {
                personsWriter.write(id.toString());
                personsWriter.newLine();
            }
        }

        System.out.println("persons.csv created : " + persons.size());
        System.out.println("friends.csv created.");
    }
}