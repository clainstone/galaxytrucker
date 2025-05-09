package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.utils.Parser;
import it.polimi.ingsw.view.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * This class manages the visual rendering and command execution for a game,
 * specifically adapting the output to a textual format intended for players interacting via a terminal.
 */
public class DrawTUI implements Draw {
    private final int OUTPUT_TO_PROMPT_SPACE = 1;
    private final PlayerView playerView;
    private final ViewModel viewModel;

    //ANSI colors area
    private final String NEWLINE = "\n";
    private final String SPACE = " ";
    private final String RED = "\u001B[31m";
    private final String GREEN = "\u001B[32m";
    private final String YELLOW = "\u001B[33m";
    private final String BLUE = "\u001B[34m";
    private final String PURPLE = "\u001B[35m";
    private final String CYAN = "\u001B[36m";
    private final String WHITE = "\u001B[37m";
    private final String RESET = "\u001B[0m";

    /*
    Map<LightPlayerStateName, Map<DrawCommandName, DrawCommand>>
     */
    private HashMap<PlayerStateName, HashMap<CommandName, DrawCommand>> drawCommands;

    /*
     * A mapping between state names and their corresponding default draw commands.
     * The purpose of this map is to streamline the rendering process by providing
     * a pre-defined, state-specific command for each state in the application (for example when the view enters
     * a new lightPlayerState).
     */
    private HashMap<PlayerStateName, DrawCommand> stateDefaultDrawCommands;


    public DrawTUI(ViewModel viewModel, PlayerView playerView) {
        this.viewModel = viewModel;
        this.playerView = playerView;
        this.drawCommands = new HashMap<>();
        this.stateDefaultDrawCommands = new HashMap<>();

        //Create commands mapping
        new DrawTUICommandMapper(drawCommands, stateDefaultDrawCommands, this).start();
    }

    /**
     * Displays the provided error message by merging it with the player state's action prompt
     * if available, and then sends the output to the player view.
     * @param error the error message to be displayed
     */
    @Override
    public void showError(String error) {
        String errorRed = RED + error + RESET;
        updatePlayerView(errorRed);
    }

    /**
     * Renders the default view for the specified player state(the first thing that you see
     * when you enter a new player state).
     *
     * @param lightPlayerStateName the name of the current light player state
     */
    @Override
    public void renderCurrentState(PlayerStateName lightPlayerStateName) {
        if (stateDefaultDrawCommands.containsKey(lightPlayerStateName)) {
            DrawCommand defaultCommand = stateDefaultDrawCommands.get(lightPlayerStateName);
            String renderedView = defaultCommand.execute(null);
            updatePlayerView(renderedView);
        }
    }

    /**
     * Executes the specified draw command for the current light player state.
     * This method assumes that security validation of the command name has already been performed
     * by the calling method, and therefore doesn't perform additional checks.
     *
     * @param lightPlayerStateName the name of the current light player state
     * @param command              the full command string to execute (command name + attributes)
     */
    @Override
    public void executeDrawCommand(PlayerStateName lightPlayerStateName, String command) {

        //Il controllo se il tipo di comando inserito é uno di quelli presenti
        //dovrebbe essere fatto dal chiamante, non viene inserito un blocco try catch apposta.
        //The first token is the command name
        CommandName commandName = CommandName.valueOf(new Scanner(command).next());
        DrawCommand drawCommand = drawCommands.get(lightPlayerStateName).get(commandName);

        //Removes first token(the command name).
        String attributes = Parser.removeFirstToken(command);

        //Calls the correct command only with a list of attributes, that list needs to be parsed.
        String result = drawCommand.execute(attributes);

        //String mergedVisualWithPrompt = mergeStateActionWithVisual(result);
        updatePlayerView(result);
    }

    /**
     * Renders the result of the most recent drawing command executed.
     * This should be called after that a player sent a command to display the last view that he sees.
     */
    @Override
    public void renderLastDrawCommand() {
        //Utile per la gui non per la tui.
    }

    @Override
    public void showHelpMessage(CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName playerStateName) {
        String string = printHelpMessage(localCommandRegistry, remoteCommandRegistry, playerStateName);
        //String mergedString = mergeStateActionWithVisual(string);
        updatePlayerView(string);
    }

    /**
     * Sends the output to the playerView
     */
    private void updatePlayerView(String output) {
        playerView.printOut(output);
    }


    /**
     * Constructs and returns a string representation of network technology choices for selection.
     *
     * @return a string representing the network technology choices available to the user.
     */
    String printNetworkChoice(String attributes) {
        String string = "Select the network technology:" +
                NEWLINE +
                "1 : Remote method invocation (RMI)" +
                NEWLINE +
                "2 : Socket";
        return string;
    }

    String printNickChoice(String attributes) {
        String string = "Select your nickname :";
        return string;
    }

    String printHelpMessage(CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName playerStateName) {
        StringBuilder builder = new StringBuilder();
        builder.append(CYAN);
        builder.append("-".repeat(10)).append(NEWLINE);
        builder.append("Info : ").append(playerView.getPlayerState().getAction()).append(NEWLINE);
        builder.append("Available commands:").append(NEWLINE);
        builder.append(">h : help").append(NEWLINE);
        builder.append(">dis : disconnect").append(NEWLINE);
        if(localCommandRegistry!=null) {
            ArrayList<CommandDefinition> commands = localCommandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(">").append(command.getName()).append(":").append(SPACE)
                        .append(command.getHints()).append(":").append(command.getDescription()).append(NEWLINE);
            }
        }
        if(remoteCommandRegistry!=null) {
            ArrayList<CommandDefinition> commands = remoteCommandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(">").append(command.getName()).append(":").append(SPACE)
                        .append(command.getHints()).append(":").append(command.getDescription()).append(NEWLINE);
            }
        }
        builder.append("-".repeat(10));
        builder.append(RESET);
        return builder.toString();
    }
}
