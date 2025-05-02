package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.Draw;
import it.polimi.ingsw.view.DrawCommand;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.ViewModel;

import java.util.HashMap;
import java.util.Scanner;

/**
 * This class manages the visual rendering and command execution for a game,
 * specifically adapting the output to a textual format intended for players interacting via a terminal.
 */
public class DrawTUI implements Draw {
    private final int OUTPUT_TO_PROMPT_SPACE = 3;
    private final PlayerView playerView;
    private final ViewModel viewModel;
    /*
     * Represents the last executed draw command in the rendering process.
     * This variable stores a reference to the most recently invoked DrawCommand
     * instance, allowing it to be accessed or re-executed as needed. It serves
     * as a mechanism to track the latest rendering action performed in the
     * link DrawTUI class, enabling functionalities such as re-rendering
     */
    private DrawCommand lastDrawAction;
    /*
     * Stores the parameters used in the last draw command execution.
     */
    private String lastDrawParameters;
    /*
    Map<LightPlayerStateName, Map<DrawCommandName, DrawCommand>>
     */
    private HashMap<String, HashMap<String, DrawCommand>> drawCommands;

    /*
     * A mapping between state names and their corresponding default draw commands.
     * The purpose of this map is to streamline the rendering process by providing
     * a pre-defined, state-specific command for each state in the application (for example when the view enters
     * a new lightPlayerState).
     */
    private HashMap<String, DrawCommand> stateDefaultDrawCommands;


    public DrawTUI(ViewModel viewModel, PlayerView playerView) {
        this.viewModel = viewModel;
        this.playerView = playerView;
        this.drawCommands = new HashMap<>();
        this.stateDefaultDrawCommands = new HashMap<>();
    }

    /*
     * Initializes the command mapping structures that associate states or specific commands
     * with their corresponding drawing operations.
     */
    private void initializeCommandMaps() {}

    /*
     * Merges a visual content with a prompt, separated by a defined number of newlines.
     */
    private String mergePromptWithVisual(String prompt, String visual) {
        final String NEWLINE = "\n";
        StringBuilder mergedContent = new StringBuilder(visual);
        for (int i = 0; i < OUTPUT_TO_PROMPT_SPACE; i++) {
            mergedContent.append(NEWLINE);
        }
        mergedContent.append(prompt);
        return mergedContent.toString();
    }

    /*
     * Merges the most recent prompt received from the server with the provided visual content.
     */
    private String mergeLastPromptWithVisual(String visual) {
        return mergePromptWithVisual(playerView.getLastPromptArrivedFromServer(), visual);
    }

    /**
     * Displays an error message to the player by merging it with the result of the last executed
     *
     * @param error The error message to be displayed.
     */
    @Override
    public void showError(String error) {
        if(lastDrawAction != null && lastDrawParameters != null) {
            String result = lastDrawAction.execute(lastDrawParameters);
            String mergedString = mergePromptWithVisual(error, result);
            updatePlayerView(mergedString);
        }
        else updatePlayerView(error);
    }


    /**
     * Renders the default view for the specified player state.
     * This method retrieves the appropriate default draw command for the given state
     * and executes it to generate the view.
     * @param lightPlayerStateName the name of the current light player state
     * @param command              the command string containing parameters for rendering
     */
    @Override
    public void renderCurrentState(String lightPlayerStateName, String command) {
        DrawCommand defaultCommand = stateDefaultDrawCommands.get(lightPlayerStateName);
        lastDrawAction = defaultCommand;
        lastDrawParameters = command;
        String renderedView = defaultCommand.execute(command);
        String mergedVisualWithPrompt = mergeLastPromptWithVisual(renderedView);
        updatePlayerView(mergedVisualWithPrompt);
    }

    /**
     * Executes the specified draw command for the current light player state.
     * This method assumes that security validation of the command name has already been performed
     * by the calling method, and therefore doesn't perform additional checks.
     *
     * @param lightPlayerStateName the name of the current light player state
     * @param command              the full command string to execute
     */
    @Override
    public void executeDrawCommand(String lightPlayerStateName, String command) {
        String commandName = new Scanner(command).next();
        DrawCommand drawCommand = drawCommands.get(lightPlayerStateName).get(commandName);
        lastDrawAction = drawCommand;
        lastDrawParameters = command;
        String result = drawCommand.execute(command);
        String mergedVisualWithPrompt = mergeLastPromptWithVisual(result);
        updatePlayerView(mergedVisualWithPrompt);
    }

    /**
     * Renders the result of the most recent drawing command executed.
     */
    @Override
    public void renderLastDrawCommand() {
        if(lastDrawAction != null && lastDrawParameters != null) {
            String result = lastDrawAction.execute(lastDrawParameters);
            String mergedVisualWithPrompt = mergeLastPromptWithVisual(result);
            updatePlayerView(mergedVisualWithPrompt);
        }
    }

    /**
     * Sends the output to the playerView
     */
    private void updatePlayerView(String output) {
        playerView.printOut(output);
    }
}
