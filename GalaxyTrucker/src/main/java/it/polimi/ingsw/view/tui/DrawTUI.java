package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.utils.Parser;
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
    private String lastDrawAttributes;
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
    }

    /**
     * Initializes the command mapping structures that associate states or specific commands
     * with their corresponding drawing operations. This can be very long.
     */
    private void initializeCommandMaps() {}


    /**
     * Merges a visual representation with a prompt by appending a specified number
     * of newline characters between them for separation.
     */
    private String mergePromptWithVisual(String prompt, String visual) {
        final String NEWLINE = "\n";
        StringBuilder mergedContent = new StringBuilder(visual);

        // Add a specified number of newline characters for separation
        mergedContent.append(NEWLINE.repeat(OUTPUT_TO_PROMPT_SPACE));

        // Append the prompt content after the newlines
        mergedContent.append(prompt);

        // Return the final combined string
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
     * @param error The error message to be displayed.
     */
    @Override
    public void showError(String error) {
        if(lastDrawAction != null && lastDrawAttributes != null) {

            //Executes the last draw action(no disappearance of the view)
            String result = lastDrawAction.execute(lastDrawAttributes);

            //Merges the renderedView(concatenate with some carriage returns) with the prompt to be visualized.
            String mergedString = mergePromptWithVisual(error, result);
            updatePlayerView(mergedString);
        }
        else updatePlayerView(error);
    }


    /**
     * Renders the default view for the specified player state(for example after state switch).
     * This method retrieves the appropriate default draw command for the given state
     * and executes it to generate the view.
     * @param lightPlayerStateName the name of the current light player state
     * @param command the command string containing parameters for rendering (command name + attributes)
     */
    @Override
    public void renderCurrentState(PlayerStateName lightPlayerStateName, String command) {

        //Il controllo se il tipo di comando inserito é uno di quelli appartenenti all'enum CommandName
        //dovrebbe essere fatto dal chiamante, non viene inserito un blocco try catch apposta
        CommandName commandName = CommandName.valueOf(command);

        //The default command depends only on the state of the player. Every default draw command is associated
        //with only one state(for this reason the map)
        DrawCommand defaultCommand = stateDefaultDrawCommands.get(lightPlayerStateName);

        //Removes first token(the command name).
        String attributes = Parser.removeFirstToken(command);

        //Saves this DrawCommand as the last executed
        lastDrawAction = defaultCommand;
        lastDrawAttributes = attributes;

        String renderedView = defaultCommand.execute(attributes);

        //Merges the renderedView(concatenate with some carriage returns) with the prompt to be visualized.
        String mergedVisualWithPrompt = mergeLastPromptWithVisual(renderedView);
        updatePlayerView(mergedVisualWithPrompt);
    }

    /**
     * Executes the specified draw command for the current light player state.
     * This method assumes that security validation of the command name has already been performed
     * by the calling method, and therefore doesn't perform additional checks.
     * @param lightPlayerStateName the name of the current light player state
     * @param command the full command string to execute (command name + attributes)
     */
    @Override
    public void executeDrawCommand(PlayerStateName lightPlayerStateName, String command) {

        //Il controllo se il tipo di comando inserito é uno di quelli appartenenti all'enum CommandName
        //dovrebbe essere fatto dal chiamante, non viene inserito un blocco try catch apposta
        CommandName commandName = CommandName.valueOf(new Scanner(command).next());
        DrawCommand drawCommand = drawCommands.get(lightPlayerStateName).get(commandName);

        //Removes first token(the command name).
        String attributes = Parser.removeFirstToken(command);

        //Saves this DrawCommand as the last executed
        lastDrawAction = drawCommand;
        lastDrawAttributes = attributes;

        //Calls the correct command only with a list of attributes, that list needs to be parsed.
        String result = drawCommand.execute(attributes);

        //Merges the renderedView(concatenate with some carriage returns) with the prompt to be visualized.
        String mergedVisualWithPrompt = mergeLastPromptWithVisual(result);
        updatePlayerView(mergedVisualWithPrompt);
    }

    /**
     * Renders the result of the most recent drawing command executed.
     */
    @Override
    public void renderLastDrawCommand() {
        if(lastDrawAction != null && lastDrawAttributes != null) {
            String result = lastDrawAction.execute(lastDrawAttributes);

            //Merges the renderedView(concatenate with some carriage returns) with the prompt to be visualized.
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
