/*
> Shahin Reaza 
> 19684736
> Object Oriented Software Engineering (COMP2003) 
> Assignment 2
*/

package edu.curtin.app;

import edu.curtin.app.ui.ConsoleDisplay;
import edu.curtin.app.util.LogSetup;
import edu.curtin.app.simulation.SimulationContext;
import edu.curtin.app.input.MessageProcessor;
import edu.curtin.app.simulation.SimulationEngine;
import edu.curtin.app.factory.SimulationEntityFactory;


/**
 * Main entry point for the Town Simulation application.
 * This class is responsible for initializing the core components of the simulation,
 * setting up logging, and starting the simulation engine.
 */
public class TownSimulator
{
   
    public static void main(String[] args) {

        // Initialize logging configuration before any other operation
        LogSetup.setup();

        // Create the simulation context which holds all simulation state and data
        SimulationContext simulationContext = new SimulationContext();

        // Create a factory to instantiate simulation entities (Towns, Railways, etc.)
        SimulationEntityFactory entityFactory = new SimulationEntityFactory();

        // Create the message processor responsible for reading and processing input events
        MessageProcessor messageProcessor = new MessageProcessor(simulationContext,entityFactory);

         // Create a console display for outputting simulation progress and status
        ConsoleDisplay consoleDisplay = new ConsoleDisplay();

        // Create the main simulation engine, injecting the core components
        SimulationEngine engine = new SimulationEngine(
            simulationContext, 
            messageProcessor, 
            consoleDisplay
        );

        // Start running the simulation loop
        engine.runSimulation();

    }
}

    