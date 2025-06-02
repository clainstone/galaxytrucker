package it.polimi.ingsw.view.lightplayerstate;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import it.polimi.ingsw.utils.MyProfiler;
import it.polimi.ingsw.utils.MyParser;
import it.polimi.ingsw.view.*;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The LightPlayerState class serves as an abstract representation of a player's state
 * within the application. It provides a framework for handling user commands,
 * managing actions and behaviors both locally and remotely, and interacting
 * with the corresponding player view. Subclasses define the specific behavior
 * for various player states. Almost every of these states has a corresponding state in the server that executes
 * business logic on the remote model.
 */
public class LightPlayerState {
    private static final Logger logger = LogManager.getLogger(LightPlayerState.class);
    /**
     * Reference to the used playerView, it can be TUIPlayerView or GUIPlayerView
     */
    protected PlayerView playerView;
    /**
     * The `localCommandMap` is used for actions or behaviors that deal with updates
     * to the local model or view, which do not require server communication. An
     * example of such commands is updating the user interface, where the local model
     * is frequently synchronized and does not depend on server-side operations.
     */
    private final HashMap<CommandName, ViewCommand> localCommandMap;
    /**
     * Holds an instance of the {@code CommandRegistry} for managing and registering
     * all available commands within the current state.
     */
    private final CommandRegistry localCommandRegistry;
    private CommandRegistry remoteCommandRegistry;
    /**
     * Represents an instance of the {@code Draw} interface used within the current player state.
     */
    private final Draw draw;
    /**
     * Name of this state
     */
    private PlayerStateName playerStateName;

    /**
     * Auto incrementale message id.
     */
    private AtomicInteger incrId;

    private final int START_ID_MAX_VALUE= (int) 10e6;


    private MyProfiler commandProfiler;

    public LightPlayerState(PlayerView playerView) {
        this.playerView = playerView;
        localCommandMap = new HashMap<>();
        localCommandRegistry = new CommandRegistry();
        remoteCommandRegistry = new CommandRegistry();
        incrId = new AtomicInteger(new Random().nextInt(START_ID_MAX_VALUE));
        commandProfiler = new MyProfiler();
        playerStateName = PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY;
        initializeLocalCommands();
        this.draw = playerView.getDrawer();
        drawContext();
    }

    /**
     * This method is responsible for defining, configuring, and registering
     * commands that are executed locally within the client application,
     * without requiring server communication.
     */
    private void initializeLocalCommands() {
        initializeLocalCommand(new CommandDefinition(CommandName.NET, "<technology>(1:RMI|2:Socket)", "choose the network technology"), this::chooseNetworkTechnology);
        initializeLocalCommand(new CommandDefinition(CommandName.P, "", "show players in game"), this::executeDrawCommand);
        //va completata con tutti gli altri comandi di visualizzazione


    }

    /**
     * Processes a given command string by analyzing the input, determining its validity, and delegating
     * the appropriate action based on the command type. Commands could include local operations or be sent to the server.
     * If the command is invalid or empty, an error message is displayed.
     *
     * @param string the command string to be processed; this should include the command name followed
     *               by any optional arguments or attributes separated by a space
     */
    public void acceptCommand(String string) throws IOException {
        // Parse the input string into tokens
        Scanner scanner = new Scanner(string);
        String commandName;
        String attributes = MyParser.removeFirstToken(string);

        if (scanner.hasNext()) {
            commandName = scanner.next().toUpperCase(Locale.US);

            switch (commandName) {
                case "H" ->{
                    drawContext();
                    break;
                }
                case "DIS" ->{
                    // Only allow disconnect if not in initial states
                    if (!playerStateName.equals(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY) && !playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME))
                        disconnect();
                    else showError("You can't execute disconnection command now");
                }
                case "CONN" ->{
                    // Only allow connecting in the CHOOSE_NICKNAME state
                    if (!playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME))
                        showError("You can't execute connection command now");
                    else connect(attributes);
                }
                case "RECONN" ->{
                    // Only allow reconnecting in the CHOOSE_NICKNAME state
                    if (!playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME))
                        showError("You can't execute reconnection command now");
                    else reconnect(attributes);
                }
                default -> {
                    try {
                        CommandName commandNameEnum = CommandName.valueOf(commandName);

                        // Execute local command if available
                        if (localCommandMap.containsKey(commandNameEnum)) {
                            localCommandMap.get(commandNameEnum).execute(string);
                        } else {

                            if (!playerStateName.equals(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY) && !playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME)) {
                                // Otherwise, send the command to the server
                                InputCommand inputCommand = createInputCommand(commandNameEnum, attributes);
                                sendCommand(inputCommand);
                            }
                            else{
                                showError("You can't execute this command now");
                            }
                        }
                    } catch (IllegalArgumentException e1) {

                        // Command name isn't recognized
                        showError("Invalid command name");
                    }
                }
            }
        } else {
            // No command entered
            showError("Empty command");
        }
    }

    /**
     * Determines if the provided string represents a help command.
     * A help command is identified by the first token in the string being "h".
     *
     * @param string the input string to be analyzed, where the first token
     *               is checked to determine if it matches the help command identifier
     * @return true if the first token of the input string is "h";
     * false otherwise
     */
    private boolean canProcessHelpCommand(String string) {
        return string.equals(CommandName.H.toString());
    }

    /**
     * Determines if the provided string represents a "disconnect" command.
     * A "disconnect" command is identified if the string matches the "DIS" command name.
     *
     * @param string the input string to be analyzed to check if it corresponds to the "disconnect" command
     * @return true if the input string matches the "disconnect" command identifier; false otherwise
     */
    private boolean canProcessDisconnectCommand(String string) {

        return string.equals(CommandName.DIS.toString());
    }

    /**
     * Determines if the provided string represents a "connect" command.
     * A "connect" command is identified if the string matches the "CONN" command name.
     *
     * @param string the input string to be analyzed
     * @return true if the input string matches the "connect" command identifier;
     * false otherwise
     */
    private boolean canProcessConnectCommand(String string) {
        return string.equals(CommandName.CONN.toString());
    }


    public void drawContext() {
        draw.showContext(localCommandRegistry, remoteCommandRegistry, playerStateName);
    }

    /**
     * Sends the specified command to the server via the associated PlayerView instance.
     * Displays an error message if a RemoteException occurs during the command transmission process.
     *
     * @param command the {@code InputCommand} object representing the command to be sent to the server.
     */
    private void sendCommand(InputCommand command) throws IOException {
        try {
            //Adds info about the command to the profiler
            commandProfiler.setCommandId(command.getMessageId(), command.getCommand());

            //Sends the command to the server
            playerView.sendCommand(command);
        } catch (RemoteException e) {
            draw.showError("An error occurred with RMI server");
        }
    }

    /**
     * Connects the player to the server using a predefined input command.
     * This method attempts to establish a connection by invoking the {@code connect} method
     * of the associated {@code PlayerView} instance
     * @param attributes the string containing the name of the player
     */
    private void connect(String attributes) throws IOException {
        try {
            Scanner scanner = new Scanner(attributes);
            if (scanner.hasNext()) {
                String nickname = scanner.next();
                playerView.setNickname(nickname);
                playerView.connect(createInputCommand(CommandName.CONN, ""));
            } else {
                showError("Enter your nickname");
            }
        } catch (RemoteException e) {
            playerStateName = PlayerStateName.CHOOSE_NICKNAME;
            draw.showError("An error occurred connecting to RMI server");
        }
    }

    /**
     * Reconnects the player to the server using a predefined input command.
     * This method attempts to re-establish a connection by invoking the {@code reconnect} method of the
     * associated {@code PlayerView} instance. When a player reconnects to the server must indicate his name.
     * @param attributes the string containing the name of the player
     */
    private void reconnect(String attributes) {
        try {
            Scanner scanner = new Scanner(attributes);
            if (scanner.hasNext()) {
                String nickname = scanner.next();
                playerView.setNickname(nickname);
                playerView.reconnect(createInputCommand(CommandName.RECONN, ""));
            } else {
                showError("Enter your nickname");
            }
        } catch (RemoteException e) {
            playerStateName = PlayerStateName.CHOOSE_NICKNAME;
            draw.showError("An error occurred reconnecting to RMI server");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Disconnects the player from the server by invoking the {@code disconnect} method
     * of the associated {@code PlayerView} instance.
     */
    private void disconnect() throws IOException {
        try {
            if(playerStateName.equals(PlayerStateName.END)) {
                //Resets the client: the player decided to quit after the end of the game
                ViewModel viewModel = playerView.getViewModel();
                viewModel.setGame(null);
                viewModel.setEventRegistry(new EventRegistry());
                resetRemoteCommandRegistry();
                playerStateName = PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY;
                drawContext();
            }
            else {
                playerView.disconnect(createInputCommand(CommandName.DIS, ""));
                resetRemoteCommandRegistry();
            }
        } catch (RemoteException e) {
            draw.showError("An error occurred disconnecting from RMI server");
        }
    }

    /**
     * Creates an {@code InputCommand} instance based on the provided command name and attributes.
     * The method sets the command name, the sender's nickname, and the attributes of the input command.
     *
     * @param commandName the {@code CommandName} representing the type of the command to be created
     * @param attributes  a string containing additional attributes or arguments associated with the command
     * @return an {@code InputCommand} instance populated with the given command name, sender's nickname, and attributes
     */
    private InputCommand createInputCommand(CommandName commandName, String attributes) {
        InputCommand inputCommand = new InputCommand();
        inputCommand.setCommand(commandName);
        inputCommand.setSender(playerView.getNickname());
        inputCommand.setAttributes(attributes);
        inputCommand.setMessageId(incrId.incrementAndGet());
        return inputCommand;
    }

    /**
     * Registers a command for local execution by adding its definition to the local command registry
     * and mapping the command in the local command map. This setup enables the command to be executed
     * within the client application without server communication.
     *
     * @param commandDefinition the {@code CommandDefinition} instance representing the details of the
     *                          command to be registered, such as its name, description, and usage hints.
     * @param command           the {@code ViewCommand} instance representing the action or behavior
     *                          associated with the command to be executed locally.
     */
    private void initializeLocalCommand(CommandDefinition commandDefinition, ViewCommand command) {

        localCommandRegistry.addCommand(commandDefinition);
        localCommandMap.put(commandDefinition.getName(), command);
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
     * Then it displays a help message to the user.
     *
     * @param error the error message to be displayed
     */
    public void showError(String error) {
        draw.showError(error);
        drawContext();
    }

    /**
     * Renders the current state of the player by delegating the rendering task to the associated Draw instance.
     */
    private void renderCurrentState() {
        draw.renderCurrentState(playerStateName);
    }

    /**
     * Executes a drawing command using the associated {@code Draw} instance.
     * This method takes the given command string and the current player's state name.
     *
     * @param command the drawing command to be executed, represented as a string
     */
    private void executeDrawCommand(String command) {
        draw.executeDrawCommand(command);
    }

    /**
     * Retrieves the name of the current player state.
     *
     * @return an instance of {@code PlayerStateName} representing the name of this player state
     */
    public PlayerStateName getPlayerStateName() {
        return playerStateName;
    }

    /**
     * Sets the current state name of the player.
     * If the new state is {@code PlayerStateName.WAIT}, the remote command registry is reset.
     *
     * @param playerStateName the {@code PlayerStateName} representing the new state to be assigned to the player
     */
    public void setPlayerStateName(PlayerStateName playerStateName) {
        if (playerStateName.equals(PlayerStateName.WAIT)) resetRemoteCommandRegistry();
        this.playerStateName = playerStateName;
    }

    /**
     * Resets the remote command registry by assigning a new {@code CommandRegistry} instance.
     * This is typically called when the player enters the WAIT state.
     */
    private void resetRemoteCommandRegistry() {
        remoteCommandRegistry = new CommandRegistry();
    }


    /**
     * Sets the remote command registry
     *
     * @param remoteCommandRegistry the {@code CommandRegistry} instance
     *                              to be set as the remote command registry.
     */
    public void setRemoteCommandRegistry(CommandRegistry remoteCommandRegistry) {
        this.remoteCommandRegistry = remoteCommandRegistry;
    }

    /**
     * Allows the player to choose a network technology for the game.
     * If the PlayerStateName is not CHOOSE_NETWORK_TECHNOLOGY, an error is displayed.
     *
     * @param command a string containing user input.
     */
    private void chooseNetworkTechnology(String command) throws IOException {
        if (playerStateName.equals(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY)) {
            String attributes = MyParser.removeFirstToken(command);
            Scanner scanner = new Scanner(attributes);
            try {
                int choice = scanner.nextInt();
                if (choice == 1) {
                    playerView.createRMIClient();
                    playerView.setNetworkTechnology(NetworkTechnology.RMI);
                    playerStateName = PlayerStateName.CHOOSE_NICKNAME;
                    drawContext();
                } else if (choice == 2) {
                    playerView.createSocketCLient();
                    playerView.setNetworkTechnology(NetworkTechnology.SOCKET);
                    playerStateName = PlayerStateName.CHOOSE_NICKNAME;
                    drawContext();
                } else {
                    showError("Please enter 1 or 2");
                }
            } catch (NoSuchElementException e) {
                showError("Invalid input");
            } catch (RemoteException | NotBoundException e) {
                playerStateName = PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY;
                showError("Error creating RMI client");
            }
        } else {
            showError("You can't decide network technology now");
        }
    }


    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID, ArrayList<Event> eventsToBeShown) {
        if (remoteCommandRegistry != null) {
            this.remoteCommandRegistry = remoteCommandRegistry;
        }
        if (playerStateName != null) {
            this.playerStateName = playerStateName;
            if (playerStateName.equals(PlayerStateName.WAIT)) {
                //Resets the remote command registry if the server imposed the WAIT state
                this.remoteCommandRegistry = new CommandRegistry();
            }
        }
        //Renders the current view only if the server sends back an id correlated to a previous request, or
        //if the server assigned a new state to the player
        if(messageID!=null || playerStateName!=null){
            draw.displayUpdate(prompt, this.playerStateName, this.remoteCommandRegistry, this.localCommandRegistry, statusCode, messageID, eventsToBeShown);
        }
    }

    /**
     * Returns the command profiler.
     * @return the command profiler.
     */
    public MyProfiler getCommandProfiler() {
        return commandProfiler;
    }

}
