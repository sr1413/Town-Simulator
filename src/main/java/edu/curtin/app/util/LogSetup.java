package edu.curtin.app.util;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * This class is to configure the logging used throughtout the simulation.
 */
public class LogSetup { 

    public static void setup() {
        
        Logger rootLogger = Logger.getLogger(""); 
        rootLogger.setLevel(Level.INFO); 

        try {
            
            FileHandler fileHandler = new FileHandler("simulation.log", true); 
            
            SimpleFormatter formatter = new SimpleFormatter();
            fileHandler.setFormatter(formatter);
            
            rootLogger.addHandler(fileHandler);

        } catch (IOException e) {
            System.err.println("WARNING: Could not initialize logger file handler: " + e.getMessage());
        }
    }
}