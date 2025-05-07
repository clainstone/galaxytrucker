package it.polimi.ingsw.view.lightplayerstate;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.InvalidInputException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.view.*;
import it.polimi.ingsw.view.lightplayerstate.wait.WaitStateLight;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.rmi.RemoteException;
import java.util.*;

/**
 * The LightPlayerState class serves as an abstract representation of a player's state
 * within the application. It provides a framework for handling user commands,
 * managing actions and behaviors both locally and remotely, and interacting
 * with the corresponding player view. Subclasses define the specific behavior
 * for various player states. Almost every of these states has a corresponding state in the server that executes
 * business logic on the remote model.
 */
public abstract class LightPlayerState {
    private static final Logger logger = LogManager.getLogger(LightPlayerState.class);


    /**
     * The `localCommandMap` is used for actions or behaviors that deal with updates
     * to the local model or view, which do not require server communication. An
     * example of such commands is updating the user interface, where the local model
     * is frequently synchronized and does not depend on server-side operations.
     */
    private HashMap<CommandName, ViewCommand> localCommandMap;

    /**
     * A list containing names of remote commands available within the current
     * state of the player. Commands contained in this list are sent every time that the state changes by
     * the server.
     */
    private ArrayList<CommandName> remoteCommandList;


    /**
     * The default fallback command that is executed when no specific local commands
     * are available. This is a type of command that is executed when a player doesn't need
     * to specify the name of the command(to say yes or no)
     */
    private ViewCommand defaultLocalCommand;


    /**
     * Holds an instance of the {@code CommandRegistry} for managing and registering
     * all available commands within the current state.
     */
    private CommandRegistry commandRegistry;

    /**
     * Represents an instance of the {@code Draw} interface used within the current player state.
     */
    private Draw draw;

    /**
     * Reference to the used playerView, it can be TUIPlayerView or GUIPlayerView
     */
    protected PlayerView playerView;

    /**
     * Name of this state
     */
    private PlayerStateName playerStateName;

    /**
     * A boolean variable that indicates whether the default transition behavior
     * is enabled or not. If true, the default transition is applied; otherwise,
     * it is not used.
     */
    private boolean defaultTransition;

    /**
     * Defines the command that triggers an automatic transition to WaitStateLight
     * right after being executed. This is considered always a remote command
     */
    private CommandName triggerCommand;

    /**
     * Constructs a new instance of LightPlayerState.
     * This constructor initializes the player state with the provided PlayerView
     * and merges the local and remote command registries.
     *
     * @param playerView      the {@code PlayerView} instance associated with this player state;
     *                        used for interacting with the player and managing view operations.
     * @param commandRegistry the {@code CommandRegistry} containing remote commands to be merged
     *                        with the player's local command registry.
     * @param playerStateName instance of the object representing the name of this state.
     */
    public LightPlayerState(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
        this.playerView = playerView;
        this.playerStateName = playerStateName;
        this.commandRegistry = commandRegistry;
        localCommandMap = new HashMap<>();
        remoteCommandList = new ArrayList<>();
        initializeLocalCommands();
        //merges command registry sent by the server with local command registry
        initializeRemoteCommands(commandRegistry);

        //get the reference to the drawer class, this can be DrawTUI or DrawGUI
        this.draw = playerView.getDrawer();
        renderCurrentState();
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
     *
     * @param string the input string representing the command to be executed
     */
    public void acceptCommand(String string) {

        if(canProcessHelpCommand(string)){
            processHelpCommand();

        }
        else if(canProcessDisconnectCommand(string)) {
            processDisconnectCommand();
            return;
        }
        else if (localCommandMap.isEmpty() && remoteCommandList.isEmpty()) {
            //executes default local command(cases when it's necessary to say yes or no, or to type a value)
           if(defaultLocalCommand!=null) defaultLocalCommand.execute(string);
        } else if (localCommandMap.isEmpty() && remoteCommandList.size() == 1) {
            //executes default remote command(the only one that arrived from server)
            executeDefaultRemoteCommand(string);
            if(defaultTransition) playerView.transition(PlayerStateName.WAIT.createState(playerView, null));
        } else {
            Scanner scanner = new Scanner(string);
            //Security check
            CommandName commandName = null;
            try {
                commandName = CommandName.valueOf(scanner.next());
            } catch (NoSuchElementException e) {

                //string is empty
                playerView.getDrawer().showError("Type a command name");
            } catch (IllegalArgumentException e) {

                //the command is not an instance of CommandName class
                playerView.getDrawer().showError("Unrecognized command name");
            }
            if (commandName != null) {
                if (localCommandMap.containsKey(commandName)) {

                    //the command is a UI/Local command
                    localCommandMap.get(commandName).execute(string);
                } else if (remoteCommandList.contains(commandName)) {
                    try {

                        //the command is a command to be sent to the server
                        InputCommand inputCommand = createInputCommand(string);
                        if (inputCommand != null) {
                            if(triggerCommand!=null && triggerCommand.equals(commandName)){

                                //player typed the trigger command
                                sendCommand(inputCommand);
                                playerView.transition(PlayerStateName.WAIT.createState(playerView, null));
                            }
                            else if(defaultTransition){

                                //default transition to the wait state is enabled after every command sent to the server
                                sendCommand(inputCommand);
                                playerView.transition(PlayerStateName.WAIT.createState(playerView, null));
                            }
                            else {
                                sendCommand(inputCommand);
                            }
                        } else throw new NullPointerException("Input command is null");
                    } catch (InvalidInputException e) {
                        playerView.getDrawer().showError("Invalid attributes number");
                    }
                } else {
                    playerView.getDrawer().showError("Invalid command name");
                }
            } else {
                throw new NullPointerException("Command name should not be null");
            }
        }
    }

    /**
     * Determines if the provided string represents a help command.
     * A help command is identified by the first token in the string being "h".
     * @param string the input string to be analyzed, where the first token
     *               is checked to determine if it matches the help command identifier
     * @return true if the first token of the input string is "h";
     *         false otherwise
     */
    private boolean canProcessHelpCommand(String string) {
        Scanner scanner = new Scanner(string);
        if(scanner.hasNext()){
            return scanner.next().equals("h");
        }
        return false;
    }

    /**
     * Determines if the provided input string indicates a disconnect command.
     * A disconnect command is identified if the first token in the string is "dis".
     * @param string the input string to be evaluated, where the first token
     *               is checked to determine if it matches the disconnect command identifier
     * @return true if the first token of the input string is "dis";
     *         false otherwise
     */
    private boolean canProcessDisconnectCommand(String string) {
        Scanner scanner = new Scanner(string);
        if(scanner.hasNext()){
            return scanner.next().equals("dis");
        }
        return false;
    }



    private void processHelpCommand() {

        //Delegates this action to current
        draw.showHelpMessage(commandRegistry);
    }

    private void processDisconnectCommand(){
        InputCommand inputCommand = new InputCommand();
        String nickname = playerView.getNickname();
        if(nickname != null){
            inputCommand.setSender(nickname);
            inputCommand.setCommand(CommandName.DISCONNECT);
            disconnect(inputCommand);
        }
        else showError("You can't disconnect from the server if you are not connected");
    }


    /**
     * Executes the default remote command based on the provided string input.
     * This method processes the given command string by appending a command name(the only one that is present in remoteCommandsList)
     * to its beginning, creating an InputCommand object, and sending it to the server.
     */
    private void executeDefaultRemoteCommand(String string) {
        String result = addCommandNameToHead(string);
        try {
            InputCommand inputCommand = createInputCommand(result);
            if (inputCommand != null) {
                //The standard connect command name is CONNECT
                if (inputCommand.getCommand().equals(CommandName.CONNECT)) {
                    connect(inputCommand);
                }
                //The standard disconnect command name is DISCONNECT
                else if (inputCommand.getCommand().equals(CommandName.DISCONNECT)) {
                    disconnect(inputCommand);
                } else sendCommand(inputCommand);
            } else throw new NullPointerException("Input command is null");
        } catch (InvalidInputException e) {
            playerView.getDrawer().showError("Invalid attributes number");
        }
    }

    /**
     * Appends the command name from the {@code remoteCommandList} to the given string
     * if exactly one command is present in the list. Throws an exception otherwise.
     * This is when there is only one remote command to execute.
     * @param string the input string to which the command name will be prepended
     * @return a new string consisting of the command name, followed by a space, and then the provided string
     * @throws IllegalStateException if the {@code remoteCommandList} contains zero or multiple elements
     */
    private String addCommandNameToHead(String string) {
        String SPACE = " ";
        if (remoteCommandList.size() == 1) {
            CommandName commandName = remoteCommandList.getFirst();
            logger.info(commandName);
            return commandName.toString() + SPACE + string;
        } else throw new IllegalStateException("Only one remote command should be present in remoteCommandList");
    }

    /**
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
            logger.error(e);
        }
    }

    /**
     * Connects to the server using the specified {@code InputCommand}.
     * This method invokes the {@code connect} operation of the associated {@code PlayerView}
     * to establish the connection
     *
     * @param inputCommand the {@code InputCommand} instance containing the connection details
     *                     to be sent to the {@code PlayerView}.
     */
    protected void connect(InputCommand inputCommand) {
        try {
            playerView.connect(inputCommand);
        } catch (RemoteException e) {
            draw.showError("An error occurred connecting to RMI server");
            logger.error(e);
        }
    }

    /**
     * Disconnects the player from the server using the provided {@code InputCommand}.
     * @param inputCommand the {@code InputCommand} containing the disconnection details
     *                     to be processed by the {@code PlayerView}.
     */
    protected void disconnect(InputCommand inputCommand) {
        try {
            playerView.disconnect(inputCommand);
        } catch (RemoteException e) {
            draw.showError("An error occurred disconnecting from RMI server");
        }
    }


    /**
     * Creates an InputCommand object from the given string parameter by processing
     * and transforming the input into the corresponding command structure.
     * This command will be then sent to the server.
     *
     * @param string the raw command string provided by the player or system input
     * @return an InputCommand object encapsulating the parsed command details
     */
    private InputCommand createInputCommand(String string) throws InvalidInputException {
        InputCommand inputCommand = new InputCommand();
        Scanner scanner = new Scanner(string);

        //Security checks are done by the caller.
        CommandName commandName = CommandName.valueOf(scanner.next());

        String playerName = playerView.getNickname();
        if (playerName != null) {
            inputCommand.setSender(playerName);
            inputCommand.setCommand(commandName);
            if (commandRegistry.containsCommand(commandName)) {
                CommandDefinition commandDefinition = commandRegistry.getCommand(commandName);
                ArrayList<String> values = new ArrayList<>();

                //Scanner starts scanning right after the string of the name of the command
                while (scanner.hasNext()) {
                    values.add(scanner.next());
                }
                if (values.size() == commandDefinition.getKeysList().size()) {
                    createAttributesMap(values, commandDefinition.getKeysList(), inputCommand);
                    return inputCommand;
                } else {

                    //This is checked by the caller
                    throw new InvalidInputException("Invalid attributes number");
                }
            } else {

                //Note : the command registry is initialized every time that a new concrete state is created
                logger.error("The commandRegistry should contain a command named " + commandName + "this is a bug");
                return null;
            }
        } else {
            logger.error("PlayerName should not be null at this point, this is a bug");
            return null;
        }
    }

    /**
     * Populates and associates a map of attributes using provided key-value pairs,
     * then assigns this map to the specified {@code InputCommand} object.
     */
    private void createAttributesMap(ArrayList<String> values, ArrayList<String> keys, InputCommand inputCommand) {
        HashMap<String, String> attributesMap = new HashMap<>();
        Iterator<String> iterator = values.iterator();

        //The check about keys and values length is done by the caller
        for (String key : keys) {
            attributesMap.put(key, iterator.next());
        }
        inputCommand.setAttributesMap(attributesMap);
    }

    /**
     * Every local command(not to be sent to the server) can be mapped to:
     * -1 A local private function(even multiples) with no draw actions(to be defined every time, for example to set the nick
     * or to choose network technology).
     * -2 {@code renderCurrentState} method of this class that calls renderCurrentState of Draw interface
     * -3 {@code executeDrawCommand} method of this class that calls executeDrawCommand of Draw interface
     * -4 {@code renderLastDrawCommand} method of this class that calls renderLastDrawCommand of Draw interface
     * Note : every implementation of this class should contain a list of initializeLocalCommand() method.
     * In this method you can also initialize the defaultCommand with {@code setDefaultLocalCommand} method
     */
    protected abstract void initializeLocalCommands();


    /**
     * Initializes the remote commands in the command registry by iterating through the list
     * of {@code CommandDefinition} objects provided in the given command registry and registering
     * each of them for remote execution.
     *
     * @param commandRegistry the {@code CommandRegistry} instance containing the remote command definitions to be initialized;
     *                        if null, no remote commands will be initialized.
     */
    protected void initializeRemoteCommands(CommandRegistry commandRegistry) {
        if (commandRegistry != null) {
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
     *
     * @param name     the unique name of the command to be initialized
     * @param hints    a description or usage hints associated with the command
     * @param keysList a list of parameter keys associated with the command, used for input processing
     * @param command  the command to map to.
     */
    protected void initializeLocalCommand(CommandName name, String hints, ArrayList<String> keysList, ViewCommand command) {
        commandRegistry.addCommand(new CommandDefinition(name, hints, keysList));
        localCommandMap.put(name, command);
    }


    /**
     * Registers a remote command by adding its definition to the command registry
     * and updating the list of remote commands with the command's name.
     *
     * @param commandDefinition the definition of the command to initialize
     */
    private void initializeRemoteCommand(CommandDefinition commandDefinition) {
        commandRegistry.addCommand(commandDefinition);
        remoteCommandList.add(commandDefinition.getName());
    }

    /**
     * Retrieves the Draw instance associated with the current player state.
     *
     * @return the Draw object used for rendering and managing display functionality
     */
    protected Draw getDrawer() {
        return draw;
    }

    /**
     * Displays an error message to the user interface through the associated Draw instance.
     *
     * @param error the error message to be displayed
     */
    protected void showError(String error) {
        draw.showError(error);
    }

    /**
     * Renders the current state of the player by delegating the rendering task to the associated Draw instance.
     */
    protected void renderCurrentState() {
        draw.renderCurrentState(playerStateName);
    }

    /**
     * Executes a drawing command using the associated {@code Draw} instance.
     * This method takes the given command string and the current player's state name.
     *
     * @param command the drawing command to be executed, represented as a string
     */
    protected void executeDrawCommand(String command) {
        draw.executeDrawCommand(playerStateName, command);
    }

    /**
     * Delegates the task of rendering the last executed draw command
     * to the associated {@code Draw} instance.
     */
    protected void renderLastDrawCommand(String command) {
        draw.renderLastDrawCommand();
    }

    /**
     * Sets the default local command to be executed when no specific local commands
     * are available or matched in the current player state.
     *
     * @param defaultLocalCommand the {@code ViewCommand} instance to be set as the default command;
     */
    protected void setDefaultLocalCommand(ViewCommand defaultLocalCommand) {
        this.defaultLocalCommand = defaultLocalCommand;
    }

    /**
     * Retrieves the name of the current player state.
     * @return an instance of {@code PlayerStateName} representing the name of this player state
     */
    public PlayerStateName getPlayerStateName() {
        return playerStateName;
    }

    /**
     * Sets the default transition state for the player state.
     * This method determines whether the player state has a default transition
     * behavior right after executing a remote command.
     * @param bool a boolean value indicating whether the default transition
     *             should be enabled (true) or disabled (false)
     */
    protected void setDefaultTransition(boolean bool){
        this.defaultTransition = bool;
    }


    /**
     * Sets a specific command as a trigger command for this player state.
     * When this command is executed by the player, it will automatically
     * transition the player to a wait state after sending the command to the server.
     * This differs from default transition behavior in that it only applies to
     * the specific command set as the trigger, rather than all commands.
     * @param commandName the {@code CommandName} to be set as the trigger command
     *                    that will cause an automatic transition to wait state
     */
    protected void setTriggerCommand(CommandName commandName) {
        this.triggerCommand = commandName;
    }

}
