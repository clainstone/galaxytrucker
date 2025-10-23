package it.polimi.ingsw.client.tui;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.*;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.utils.EventRegistry;
import it.polimi.ingsw.utils.MyParser;
import it.polimi.ingsw.utils.MyProfiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.rmi.ConnectException;
import java.rmi.NotBoundException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Serves as an abstract representation of a player's state within the application.
 * It provides a framework for handling user commands, managing actions and behaviors
 * both locally and remotely, and interacting with the corresponding player client.
 * Subclasses define the specific behavior for various player states.
 * Almost every one of these states has a corresponding state in the server that executes
 * business logic on the remote model.
 *
 * @author Alessandro Palliccia
 * @author Daniele Panza
 */
public class TUIClientController implements ClientController {
    private static final Logger logger = LogManager.getLogger(TUIClientController.class);

    /**
     * Static instance of this class.
     * There is one for each client.
     * It is needed to store information, like the player name and the current player state.
     */
    private static TUIClientController instance;
    private final int START_ID_MAX_VALUE = (int) 10e6;
    private final NetworkManager networkManager;
    /**
     * The `localCommandMap` is used for actions or behaviors that deal with updates
     * to the local model or client, which do not require server communication. An
     * example of such commands is updating the user interface, where the local model
     * is frequently synchronized and does not depend on server-side operations.
     */
    private final HashMap<CommandName, ViewCommand> localCommandMap;
    /**
     * Auto incremental message id.
     */
    private final AtomicInteger incrId;
    private final MyProfiler commandProfiler;
    private String nickname;
    private DrawTUI draw;
    /**
     * Holds an instance of the {@link CommandRegistry} for managing and registering
     * nearly all available remote commands within the current state.
     * Not all the available remote commands are saved here:
     * some remote commands, like DIS, CONN and RECONN, are stored locally.
     */
    private CommandRegistry remoteCommandRegistry;
    /**
     * Name of the current {@link PlayerState}.
     */
    private PlayerStateName playerStateName;
    /**
     * Cached prompt to be displayed when in WAIT state.
     * Gets emptied after receiving an input from the player,
     * or after receiving an update from the server with a new player state.
     */
    private String cachedPrompt;

    /**
     * Cached status code to be used for displaying cached prompt when in WAIT state.
     * Gets emptied after receiving an input from the player,
     * or after receiving an update from the server with a new player state.
     */
    private StatusCode cachedStatusCode;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that creates most of the client and initializes the local commands.
     *
     * @param ip   host's address
     * @param port broadcast's port
     */
    private TUIClientController(String ip, int port) {
        networkManager = new NetworkManager(ip, port, this);
        localCommandMap = new HashMap<>();
        remoteCommandRegistry = new CommandRegistry();
        incrId = new AtomicInteger(new Random().nextInt(START_ID_MAX_VALUE));
        commandProfiler = new MyProfiler();
        playerStateName = PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY;
        initializeLocalCommands();
        this.draw = new DrawTUI();
        draw.drawStart();
        drawContext();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Creates a new instance of this class, thus starting the client.
     *
     * @param ip   host's address
     * @param port broadcast's port
     */
    public static void start(String ip, int port) {
        instance = new TUIClientController(ip, port);
    }

    /**
     * Processes a given command string by analyzing the input, determining its validity, and delegating
     * the appropriate action based on the {@link InputCommand} type. Commands could include local operations or be sent to the server.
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

        cachedPrompt = null;
        cachedStatusCode = null;

        if (scanner.hasNext()) {
            commandName = scanner.next().toUpperCase(Locale.US);

            switch (commandName) {
                case "H" -> {
                    drawContext();
                }
                case "DIS" -> {
                    //Allow disconnect if not in initial states
                    if (!playerStateName.equals(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY) && !playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME))
                        disconnect();
                    else showError("You can't execute disconnection command now");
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
                                execute(inputCommand);
                            } else {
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

    public void drawContext() {
        // draw.showContext(localCommandRegistry, remoteCommandRegistry, playerStateName);
        draw.showContext(getCurrentLocalCommands(playerStateName), remoteCommandRegistry, playerStateName);
    }

    /**
     * Displays the current context
     * Displays an error message to the user interface through the associated {@link DrawTUI} instance.
     * Then it displays a help message to the user. {@link #drawContext()}
     *
     * @param error the error message to be displayed
     */
    public void showError(String error) {
        drawContext();
        draw.showError(error);
    }

    /**
     * cleares the screen with {@link ProcessBuilder}, based on the OS used
     */
    public static void clearScreen() {
        try {
            //Windows compatibility
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            }
            //Unix-like compatibility
            else {
                new ProcessBuilder("clear").inheritIO().start().waitFor();
                new ProcessBuilder("clear").inheritIO().start().waitFor();
            }
        } catch (IOException | InterruptedException e) {

            System.err.println("Errore durante la pulizia della console: " + e.getMessage());
        }
    }

/*================================GETTERS AREA==================================*/
    /**
     * Returns the static instance of this class.
     *
     * @return the current instance of this class
     */
    public static TUIClientController getInstance() {
        return instance;
    }

    /**
     * Returns the command profiler.
     *
     * @return the command profiler.
     */
    public MyProfiler getCommandProfiler() {
        return commandProfiler;
    }

    /**
     * Initializes all the commands whose information is stored locally within the client application.
     * Defines, configures, and registers commands that are either executed locally, within
     * the client application without requiring server communication, or whose input information
     * is stored only locally, withing the client application.
     *
     * @author Alessandro Palliccia
     * @author Daniele Panza
     */
    private void initializeLocalCommands() {
        initializeLocalCommand(CommandName.NET, this::chooseNetworkTechnology);
        initializeLocalCommand(CommandName.PLAYERS, this::executeDrawCommand);
        initializeLocalCommand(CommandName.UN, this::executeDrawCommand);
        initializeLocalCommand(CommandName.BOARD, this::executeDrawCommand);
        initializeLocalCommand(CommandName.SHIP, this::executeDrawCommand);
        initializeLocalCommand(CommandName.CONN, this::connect);
        initializeLocalCommand(CommandName.DIS, this::executeDrawCommand);
        initializeLocalCommand(CommandName.RECONN, this::reconnect);
    }

    private CommandRegistry getCurrentLocalCommands(PlayerStateName currentStateName) {
        CommandRegistry localCommandRegistry = new CommandRegistry();

        switch (currentStateName) {
            case CHOOSE_NETWORK_TECHNOLOGY:
                localCommandRegistry.addCommand(new CommandDefinition(CommandName.NET, "<technology>(1:RMI|2:Socket)", "choose the network technology"));
                break;
            case CHOOSE_NICKNAME:
                localCommandRegistry.addCommand(new CommandDefinition(CommandName.CONN, "<nickname>", "connect"));
                localCommandRegistry.addCommand(new CommandDefinition(CommandName.RECONN, "<nickname>", "reconnect"));
                break;
        }

        if (!currentStateName.equals(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY) && !currentStateName.equals(PlayerStateName.CHOOSE_NICKNAME)) {
            localCommandRegistry.addCommand(new CommandDefinition(CommandName.DIS, "", "disconnect"));
        }

        if (LocalModel.getInstance().getGame() != null) {
            localCommandRegistry.addCommand(new CommandDefinition(CommandName.PLAYERS, "", "show players in game"));
            localCommandRegistry.addCommand(new CommandDefinition(CommandName.UN, "", "show uncovered tiles"));
            localCommandRegistry.addCommand(new CommandDefinition(CommandName.BOARD, "", "show flight board"));
            localCommandRegistry.addCommand(new CommandDefinition(CommandName.SHIP, "<player nickname>(leave empty for yours)", "show player ship"));
        }

        return localCommandRegistry;

        //allora, comando NET solo per lo stato CHOOSE_NETWORK_TECHNOLOGY
        //comando CONN e RECONN solo nello stato CHOOSE_NICKNAME
        //comando DIS in tutti gli altri, eccetto CHOOSE_NETWORK_TECHNOLOGY e CHOOSE_NICKNAME
        //comandi P, UN, BOARD, SHIP vanno mostrati in tutti gli stati dopo che è stato creato il gioco
    }

    /**
     * Sends the specified command to the server via the associated PlayerView instance.
     * Displays an error message if a RemoteException occurs during the command transmission process.
     *
     * @param command the {@code InputCommand} object representing the command to be sent to the server.
     */
    private void execute(InputCommand command) throws IOException {
        try {
            //Adds info about the command to the profiler
            commandProfiler.setCommandId(command.getMessageId(), command.getCommand());
            networkManager.execute(command);
        } catch (ConnectException | NotBoundException e) {
            draw.showError("An error occurred with RMI server");
        }
    }

    /**
     * Connects the player to the server using a predefined input command.
     * This method attempts to establish a connection by invoking the {@code connect} method
     * of the associated {@code PlayerView} instance
     *
     * @param command the user input
     */
    private void connect(String command) throws IOException {
        //Allows connecting if in the correct state
        if (playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME)) {
            String attributes = MyParser.removeFirstToken(command);
            Scanner scanner = new Scanner(attributes);

            try {
                if (scanner.hasNext()) {
                    nickname = scanner.next();
                    InputCommand inputCommand = createInputCommand(CommandName.CONN, "");
                    networkManager.connect(inputCommand);
                } else {
                    showError("Enter your nickname");
                }
            } catch (NotBoundException | IOException | InterruptedException e) {
                playerStateName = PlayerStateName.CHOOSE_NICKNAME;
                draw.showError("An error occurred connecting to RMI server");
            }
        } else showError("You can't execute connection command now");
    }

    /**
     * Reconnects the player to the server using a predefined input command.
     * This method attempts to re-establish a connection by invoking the {@code reconnect} method of the
     * associated {@code PlayerView} instance. When a player reconnects to the server must indicate his name.
     *
     * @param command the user input
     */
    private void reconnect(String command) {
        //Allows reconnecting if in the correct state
        if (playerStateName.equals(PlayerStateName.CHOOSE_NICKNAME)) {
            String attributes = MyParser.removeFirstToken(command);
            Scanner scanner = new Scanner(attributes);

            try {
                if (scanner.hasNext()) {
                    this.nickname = scanner.next();
                    InputCommand inputCommand = createInputCommand(CommandName.RECONN, "");
                    networkManager.reconnect(inputCommand);
                } else {
                    showError("Enter your nickname");
                }
            } catch (NotBoundException | IOException e) {
                playerStateName = PlayerStateName.CHOOSE_NICKNAME;
                draw.showError("An error occurred reconnecting to RMI server");
            }
        } else showError("You can't execute reconnection command now");
    }

    /**
     * Disconnects the player from the server by invoking the {@code disconnect} method
     * of the associated {@code PlayerView} instance: {@link NetworkManager#disconnect(InputCommand)}
     */
    private void disconnect() {
        if (playerStateName.equals(PlayerStateName.END)) {

            LocalModel.getInstance().setGame(null);
            LocalModel.getInstance().setEventRegistry(new EventRegistry());
            resetRemoteCommandRegistry();
            playerStateName = PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY;
            drawContext();
        } else {
            try {
                InputCommand inputCommand = createInputCommand(CommandName.DIS, "");
                networkManager.disconnect(inputCommand);
                resetRemoteCommandRegistry();
            } catch (NotBoundException | IOException e) {
                showError("An error occurred disconnecting from server");
            }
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
        inputCommand.setSender(nickname);
        inputCommand.setAttributes(attributes);
        inputCommand.setMessageId(incrId.incrementAndGet());
        return inputCommand;
    }

    /**
     * Registers a command for local execution by mapping the command and its name in the local command map.
     * This setup enables the command to be executed within the client application without server communication.
     *
     * @param commandName the name of the command to be registered
     * @param command     the {@code ViewCommand} instance representing the action or behavior
     *                    associated with the command to be executed locally
     */
    private void initializeLocalCommand(CommandName commandName, ViewCommand command) {
        localCommandMap.put(commandName, command);
    }

    /**
     * Renders the current state of the player by delegating the rendering task to the associated Draw instance.
     */
    private void renderCurrentState() {
        draw.renderCurrentState(playerStateName);
    }

    /**
     * Executes a draw command via the associated {@link DrawTUI} instance.
     *
     * @param command the draw command to be executed, composed of the draw command name and its attributes
     */
    private void executeDrawCommand(String command) {
        draw.executeDrawCommand(command);
    }

    /**
     * Resets the remote command registry by assigning a new {@code CommandRegistry} instance.
     * This is typically called when the player enters the WAIT state. {@link it.polimi.ingsw.controller.playerController.playerstate.general.WaitState}
     */
    private void resetRemoteCommandRegistry() {
        remoteCommandRegistry = new CommandRegistry();
    }

    /**
     * Allows the player to choose a network technology for the game.
     * If the PlayerStateName is not CHOOSE_NETWORK_TECHNOLOGY, an error is displayed. {@link PlayerStateName#CHOOSE_NETWORK_TECHNOLOGY}
     *
     * @param command a string containing user input
     */
    private void chooseNetworkTechnology(String command) {
        if (playerStateName.equals(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY)) {
            String attributes = MyParser.removeFirstToken(command);
            Scanner scanner = new Scanner(attributes);

            try {
                int choice = scanner.nextInt();
                if (choice == 1) {
                    networkManager.updateNetworkTechnology(NetworkTechnology.RMI);
                    playerStateName = PlayerStateName.CHOOSE_NICKNAME;
                    drawContext();
                } else if (choice == 2) {
                    networkManager.updateNetworkTechnology(NetworkTechnology.SOCKET);
                    playerStateName = PlayerStateName.CHOOSE_NICKNAME;
                    drawContext();
                } else {
                    showError("Please enter 1 or 2");
                }
            } catch (NotBoundException | IOException e) {
                playerStateName = PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY;
                showError("Network error");
            } catch (NoSuchElementException e) {
                showError("Please enter a number");
            }
        } else {
            showError("You can't decide network technology now");
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID, Boolean timerTrigger) {
        if (remoteCommandRegistry != null) {
            this.remoteCommandRegistry = remoteCommandRegistry;
        }
        if (playerStateName != null) {
            if (playerStateName != this.playerStateName) {
                cachedPrompt = null;
                cachedStatusCode = null;
            }

            if (prompt != null) {
                cachedPrompt = prompt;
                cachedStatusCode = statusCode;
            }

            this.playerStateName = playerStateName;
            if (playerStateName.equals(PlayerStateName.WAIT)) {
                //Resets the remote command registry if the server imposed the WAIT state
                this.remoteCommandRegistry = new CommandRegistry();
            }
        }
        //Renders the current client only if the server sends back an id correlated to a previous request, or
        //if the server assigned a new state to the player
        if (messageID != null || playerStateName != null || this.playerStateName.equals(PlayerStateName.WAIT)) {
            clearScreen();

            if (this.playerStateName.equals(PlayerStateName.WAIT)) {
                prompt = cachedPrompt;
                statusCode = cachedStatusCode;
            }

            //  draw.displayUpdate(prompt, this.playerStateName, this.remoteCommandRegistry, this.localCommandRegistry, statusCode, messageID);
            draw.displayUpdate(prompt, this.playerStateName, this.remoteCommandRegistry, getCurrentLocalCommands(this.playerStateName), statusCode, messageID);
        }
    }

    public String getNickname() {
        return nickname;
    }

    @Override
    public void notifyError(String text) {

    }

}
