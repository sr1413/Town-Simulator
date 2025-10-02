package edu.curtin.app.ui;

import edu.curtin.app.model.Railway;
import edu.curtin.app.model.Town;
import edu.curtin.app.simulation.SimulationContext;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Generates a GraphViz DOT file representation of the current town and railway network.
 * The DOT file ("simoutput.dot") is updated only if the network structure or
 * railway statuses have changed since the last generation.
 */

public class DotFileGenerator {
    private static final Logger LOGGER = Logger.getLogger(DotFileGenerator.class.getName());
    private String previousDotContentChecksum = null; // Store a checksum/hash of the last written content

    public void generateAndWriteDotFileIfNeeded(SimulationContext context, String filename) {
        StringBuilder dotBuilder = new StringBuilder();
        dotBuilder.append("graph TownsNetwork {\n");


        // town names sorted alphabetically for consistent output
        Collection<Town> towns = context.getAllTowns();
        SortedSet<String> sortedTownNames = new TreeSet<>();
        for (Town town : towns) {
            sortedTownNames.add(town.getName());
        }

        if (sortedTownNames.isEmpty() && context.getAllRailways().isEmpty()) {
            LOGGER.fine(() ->"Nothing to write. Graph is empty");
        }
        
        for (String townName : sortedTownNames) {
            dotBuilder.append("    \"").append(townName).append("\";\n"); // Quote town names
        }
        if (!sortedTownNames.isEmpty()) {
             dotBuilder.append("\n"); // Blank line before railways only if there were towns
        }

        // List railways, sorted for consistency
        List<String> railwayDotStrings = context.getAllRailways().stream()
            .map(Railway::getDotEdgeRepresentation)
            .sorted() // Sort based on the string representation
            .collect(Collectors.toList());

        for (String railwayStr : railwayDotStrings) {
            dotBuilder.append(railwayStr).append(";\n"); // Add semicolon at the end of edge definitions
        }

        dotBuilder.append("}\n");
        String currentDotContent = dotBuilder.toString();
        
        String currentChecksum = Integer.toString(currentDotContent.hashCode());

        // Write only if content has changed (or it's the first time)
        if (previousDotContentChecksum == null || !previousDotContentChecksum.equals(currentChecksum)) {
            LOGGER.info(() ->"Network structure changed or first run, writing " + filename);
            try (PrintWriter out = new PrintWriter(new FileWriter(filename))) { // Overwrites existing file
                out.print(currentDotContent);
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, e, () ->  "Could not write DOT file: " + filename);
            }
            previousDotContentChecksum = currentChecksum;
        } else {
            LOGGER.fine(() ->"No change in network structure, DOT file not overwritten."); 
        }
    }
}