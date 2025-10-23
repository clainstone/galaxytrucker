package it.polimi.ingsw.utils;

import it.polimi.ingsw.client.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Utility class used to profile the execution time of a command
 */
public class MyProfiler {
    private static final Logger logger = LogManager.getLogger(MyProfiler.class);
    private int commandId;
    private long startTime;

    private CommandName commandName;

/*================================CONSTRUCTORS AREA==================================*/
    public MyProfiler() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Sets the commandId and the commandName for the command to be profiled.
     *
     * @param commandId   the id of the command to be profiled
     * @param commandName the name of the command to be profiled
     */
    public void setCommandId(int commandId, CommandName commandName) {
        this.commandId = commandId;
        this.commandName = commandName;
        startTime = System.nanoTime();
    }

    /**
     * Profiles the execution time of the command with the given commandId.
     *
     * @param commandId the id of the command to be profiled
     */
    public void profile(Integer commandId) {
        if (commandId != null && commandId == this.commandId) {
            long endTime = System.currentTimeMillis();
            logger.info("Command {} executed in {} ms", commandName, (endTime - startTime) * 1000000);
        }
    }


}
