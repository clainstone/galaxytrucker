package it.polimi.ingsw.view.lightplayerstate;

import it.polimi.ingsw.exceptions.InvalidInputException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.view.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.rmi.RemoteException;
import java.util.*;

/**
 * The LightPlayerState class serves as an abstract representation of a player's state
 * within the application. It provides a framework for handling user commands,
 * managing actions and behaviors both locally and remotely, and interacting
 * with the corresponding player view. Subclasses define the specific behavior
 * for various player states. Every of these states has a corresponding state in the server that executes
 * business logic on the remote model.
 */
public abstract class LightPlayerState {
    private static Logger logger = LogManager.getLogger(LightPlayerState.class);


    /**
     * The `localCommandMap` is used for actions or behaviors that deal with updates
     * to the local model or view, which do not require server communication. An
     * example of such commands is updating the user interface, where the local model
     * is frequently synchronized and does not depend on server-side operations.
     */
    protected HashMap<String, ViewCommand> localCommandMap;

    /**
     * A list containing the definitions or names of remote commands available within the current
     * state of the player. Commands contained in this list are sent every time that the state changes by
     * the server.
     */
    protected ArrayList<String> remoteCommandList;


    /**
     * The default fallback command that is executed when no specific local commands
     * are available or when the input command does not match any registered commands.
     */
    protected ViewCommand defaultLocalCommand;


    /**
     * Holds an instance of the {@code CommandRegistry} for managing and registering
     * all available commands within the current state.
     */
    protected CommandRegistry commandRegistry;

    protected Draw draw;

    /**
     * Reference to the used playerView, it can be TUIPlayerView or GUIPlayerView
     */
    protected PlayerView playerView;

    /**
     * Name of this state
     */
    private String name;



    /**
     * Constructs a new instance of LightPlayerState.
     * This constructor initializes the player state with the provided PlayerView
     * and merges the local and remote command registries.
     * @param playerView the {@code PlayerView} instance associated with this player state;
     *                   used for interacting with the player and managing view operations.
     * @param commandRegistry the {@code CommandRegistry} containing remote commands to be merged
     *                        with the player's local command registry.
     */
    public LightPlayerState(PlayerView playerView, CommandRegistry commandRegistry) {
        this.playerView = playerView;

        //the implementation of this method is different in all classes
        initializeLocalCommands();

        //merges command registry sent by the server with local command registry
        initializeRemoteCommands(commandRegistry);

        //get the reference to the drawer class, this can be DrawTUI or DrawGUI
        this.draw = playerView.getDrawer();
    }

    /**
     * Processes and executes a command string received from the user input.
     * This method routes the command to the appropriate handler based on its type:
     * -If no local commands are available (localCommandMap is empty), it executes
     * the defaultLocalCommand(this is useful when it's necessary to type only a nickname).
     * -Otherwise, it parses the first token as the command name and:
     * - If it matches a local command, executes it directly within the view (used for UI actions)
     * - If it matches a remote command, packages it as an InputCommand and sends it to the server
     * - If no match is found, shows an error message(to the player)
     * @param string the input string representing the command to be executed
     */
    public void acceptCommand(String string) {
        if (localCommandMap.isEmpty()) {
            // When no specific commands are available, execute the default visualization command
            // This doesn't require a command name in the terminal input
            defaultLocalCommand.execute(string);
        } else {
            Scanner scanner = new Scanner(string);
            //Security check
            String commandName = null;
            try {
                commandName = scanner.next();
            } catch (NoSuchElementException e) {
                playerView.getDrawer().showError("Type a command name");
            }
            if (commandName != null) {
                if (localCommandMap.containsKey(commandName)) {
                    //this can be a command to perform action on PlayerView(set the nickname), or a command to send to
                    //DrawTUI class because is a draw command
                    localCommandMap.get(commandName).execute(string);
                } else if (remoteCommandList.contains(commandName)) {
                    try {
                        InputCommand inputCommand = createInputCommand(string);
                        if (inputCommand != null) {
                            sendCommand(inputCommand);
                        } else throw new NullPointerException("Input command is null");
                    } catch (InvalidInputException e) {
                        playerView.getDrawer().showError(e.getMessage());
                    }
                } else {
                    playerView.getDrawer().showError("Invalid command name");
                }
            } else {
                throw new NullPointerException("Command name should not be null, the because of the catch of NoSuchElementException");
            }
        }
    }

    /*
     * Sends an InputCommand to the associated PlayerView in order to be sent to the server.
     */
    protected void sendCommand(InputCommand command) {
        try {

            //Sends the command to the server
            playerView.sendCommand(command);

            //Re-renders the last rendered output.
            draw.renderLastDrawCommand();
        } catch (RemoteException e) {
            draw.showError("An error occurred with RMI server");
        }
    }

    /**
     * Creates an InputCommand object from the given string parameter by processing
     * and transforming the input into the corresponding command structure.
     * This command will be then sent to the server.
     * @param string the raw command string provided by the player or system input
     * @return an InputCommand object encapsulating the parsed command details
     */
    protected InputCommand createInputCommand(String string) throws InvalidInputException {
        InputCommand inputCommand = new InputCommand();
        Scanner scanner = new Scanner(string);

        //The first word is the command
        String commandName = scanner.next();
        String playerName = playerView.getNickname();
        if (playerName != null) {
            inputCommand.setSender(playerName);
            inputCommand.setCommand(commandName);
            if (commandRegistry.containsCommand(commandName)) {
                CommandDefinition commandDefinition = commandRegistry.getCommand(commandName);
                ArrayList<String> values = new ArrayList<>();

                //Scanner start scanning right after the string of the name of the command
                while (scanner.hasNext()) {
                    values.add(scanner.next());
                }
                if (values.size() == commandDefinition.getKeysList().size()) {
                    createAttributesMap(values, commandDefinition.getKeysList(), inputCommand);
                    return inputCommand;
                } else {
                    throw new InvalidInputException("Invalid input lenght");
                }
            } else {
                logger.error("The commandRegistry should contain a command named " + commandName + "this is a bug");
                return null;
            }
        } else {
            logger.error("PlayerName should not be null at this point, this is a bug");
            return null;
        }
    }

    /*
     * Populates and associates a map of attributes using provided key-value pairs,
     * then assigns this map to the specified {@code InputCommand} object.
     */
    protected void createAttributesMap(ArrayList<String> values, ArrayList<String> keys, InputCommand inputCommand) {
        HashMap<String, String> attributesMap = new HashMap<>();
        Iterator<String> iterator = values.iterator();
        for (String key : keys) {
            attributesMap.put(key, iterator.next());
        }
        inputCommand.setAttributesMap(attributesMap);
    }

    /**
     * The implementation should contain a list of initializeLocalCommand calls, or defaultLocalCommand declaration.
     */
    protected abstract void initializeLocalCommands();

    /**
     * Update local command registry with that sent by the server.
     *
     * @param commandRegistry the command registry to merge with local command registry
     */
    protected void initializeRemoteCommands(CommandRegistry commandRegistry) {
        if(commandRegistry!=null) {
            if (this.commandRegistry == null) {
                this.commandRegistry = new CommandRegistry();
            }
            ArrayList<CommandDefinition> commands = commandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                initializeRemoteCommand(command);
            }
        }
    }

    /**
     * Registers a new local command by adding its definition to the command registry. This function is responsible for mapping
     * a command name to its behavior within the local context of the player state.
     * @param name the unique name of the command to be initialized
     * @param hints a description or usage hints associated with the command
     * @param keysList a list of parameter keys associated with the command, used for input processing
     */
    protected void initializeLocalCommand(String name, String hints, ArrayList<String> keysList, ViewCommand command) {
        commandRegistry.addCommand(new CommandDefinition(name, hints, keysList));
        localCommandMap.put(name, command);
    }


    /**
     * Registers a remote command by adding its definition to the command registry
     * and updating the list of remote commands with the command's name.
     * @param commandDefinition the definition of the command to initialize
     */
    protected void initializeRemoteCommand(CommandDefinition commandDefinition) {
        commandRegistry.addCommand(commandDefinition);
        remoteCommandList.add(commandDefinition.getName());
    }





}
