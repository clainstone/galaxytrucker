package it.polimi.ingsw.client.tui;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Board.ConcreteDice;
import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Board.LightPlayer;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Deck.Deck;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Player.ScoreBoard;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.utils.BoxPrinter;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import it.polimi.ingsw.utils.MyParser;
import it.polimi.ingsw.client.*;

import java.util.*;

/**
 * Manages the visual rendering and command execution in the TUI, on the client application.
 * It specifically adapts the output to a textual format intended for players interacting via a terminal.
 *
 * @author Alessandro Palliccia
 * @author Daniele Panza
 */
public class DrawTUI {
    //ANSI colors area
    private final String NEWLINE = "\n";
    private final String SPACE = " ";
    private final String UNDERLINE = "_";
    private final String SLASH = "/";
    private final String BACKSLASH = "\\";
    private final String VERTICAL_LINE = "|";
    private final String EQUAL = "=";
    private final String TAB = "\t";
    private final String RED = "\u001B[31m";
    private final String GREEN = "\u001B[32m";
    private final String YELLOW = "\u001B[33m";
    private final String BLUE = "\u001B[34m";
    private final String PURPLE = "\u001B[35m";
    private final String CYAN = "\u001B[36m";
    private final String WHITE = "\u001B[37m";
    private final String RED_BACKGROUND = "\u001B[41m";
    private final String GREEN_BACKGROUND = "\u001B[42m";
    private final String YELLOW_BACKGROUND = "\u001B[43m";
    private final String BLUE_BACKGROUND = "\u001B[44m";
    private final String RESET = "\u001B[0m";
    private final String YELLOW_CRATE = YELLOW + "[]" + RESET;
    private final String BLUE_CRATE = BLUE + "[]" + RESET;
    private final String RED_CRATE = RED + "[]" + RESET;
    private final String GREEN_CRATE = GREEN + "[]" + RESET;
    private final String TROPHY = "\uD83C\uDFC6";
    private final String ROCKET = "\uD83D\uDE80";
    private final String CROSS_MARK = "\u274C";

    /**
     * A mapping between command names and their corresponding draw commands.
     * It is used for local commands, as it allows to directly execute a specific
     * draw command upon receiving a command from the player client.
     */
    private HashMap<CommandName, DrawCommand> drawCommands;

    /**
     * A mapping between state names and their corresponding default draw commands.
     * The purpose of this map is to streamline the rendering process by providing
     * a pre-defined, state-specific command for each state in the application
     * (these commands are then used, for example, when the client enters a new player state).
     */
    private HashMap<PlayerStateName, DrawCommand> stateDefaultDrawCommands;

    /**
     * Indicates whether all the players have placed their rockets or not.
     * It is updated by printFlightBoard, and used by printComplexFlightBoard
     */
    private boolean rocketsPlaced;

    /**
     * Class constructor.
     * It maps the draw commands to their respective command name.
     *
     * @see DrawTUICommandMapper logic behind command mapping
     */
    public DrawTUI() {
        this.drawCommands = new HashMap<>();
        this.stateDefaultDrawCommands = new HashMap<>();

        //Create command mappings
        new DrawTUICommandMapper(drawCommands, stateDefaultDrawCommands, this).start();
    }

    /**
     * Displays the provided error message.
     * It does so by coloring the error message red, and sending the output to the player screen.
     *
     * @param error the error message to be displayed
     */
    public void showError(String error) {
        String errorRed = RED + error + RESET;
        updatePlayerView(errorRed);
    }

    /**
     * Renders and displays the default draw command associated with the specified player state.
     * The default draw command is the main output that you see when you are in a specific player state.
     *
     * @param playerStateName the name of the current player state
     */
    public void renderCurrentState(PlayerStateName playerStateName) {
        if (stateDefaultDrawCommands.containsKey(playerStateName)) {
            DrawCommand defaultCommand = stateDefaultDrawCommands.get(playerStateName);
            String renderedView = defaultCommand.execute(null);
            updatePlayerView(renderedView);
        }
    }

    /**
     * Executes a drawing command based on the provided input string.
     * The input command string is parsed to identify the command name and its associated attributes.
     * The appropriate draw command is then executed with the parsed attributes, and the resulting output is sent to the player's screen.
     *
     * @param command the name of the draw command to be executed.
     *                The string includes a command name as its first token followed by the attributes.
     */
    public void executeDrawCommand(String command) {
        //The control about the presence of the first token is done by the caller
        CommandName commandName = CommandName.valueOf(new Scanner(command).next().toUpperCase(Locale.US));
        DrawCommand drawCommand = drawCommands.get(commandName);

        //Removes first token(the command name).
        String attributes = MyParser.removeFirstToken(command);

        //Calls the correct command only with a list of attributes, that list needs to be parsed.
        String result = drawCommand.execute(attributes);

        updatePlayerView(result);
    }

    /**
     * Pieces together and shows to the player's screen the context based on the info provided.
     * The context is composed of the help message, with the available commands' info, the action log and,
     * in case there is one mapped to the provided player state, the associated default draw command.
     *
     * @param localCommandRegistry the command registry containing the information about the locally saved commands available in the provided state
     * @param remoteCommandRegistry the command registry with the information about all the remotely saved commands available in the provided state
     * @param playerStateName the name of the player state that needs to be represented
     */
    public void showContext(CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName playerStateName) {

        int MAX_EVENTS_TO_PRINT = 20;

        StringBuilder helpBuilder = printHelpMessage(localCommandRegistry, remoteCommandRegistry, playerStateName);

        StringBuilder eventsBuilder = printEvents(MAX_EVENTS_TO_PRINT);

        StringBuilder mergedBoxes = BoxPrinter.printBoxes(helpBuilder, eventsBuilder);

        updatePlayerView(mergedBoxes.toString());

        renderCurrentState(playerStateName);
    }

    private void printPrompt(String prompt, StatusCode statusCode) {
        if (prompt != null) {
            if (statusCode != null) {
                if (statusCode.equals(StatusCode.OK)) prompt = GREEN + prompt + RESET;
                else prompt = RED + prompt + RESET;
            }
            updatePlayerView(prompt);
        }
    }

    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry,
                              CommandRegistry localCommandRegistry, StatusCode statusCode, Integer messageID) {


        //First: the help message
        showContext(localCommandRegistry, remoteCommandRegistry, playerStateName);

        //Second: the message from the server
        printPrompt(prompt, statusCode);

        // Third: prints player-specific, or generic events arrived from the server.
        //printEvents(eventsToBeShown);


    }

    private StringBuilder printEvents(int numbers) {
        EventRegistry eventRegistry = LocalModel.getInstance().getEventRegistry();
        if (eventRegistry != null) {
            ArrayList<Event> events = eventRegistry.getLastEvents(numbers);

            StringBuilder result = new StringBuilder();
            for (Event event : events) {
                String eventString = drawEvent(event, event.getPlayer());
                result.append(eventString);
                result.append(NEWLINE);
            }
            return result;
        } else {
            return new StringBuilder();
        }
    }


    private String drawEvent(Event event, String playerNickname) {
        StringBuilder builder = new StringBuilder();
        builder.append(WHITE).append("[").append(event.getTimeStamp().toString()).append("]").append(RESET);
        builder.append(SPACE);
        if (playerNickname == null) {
            builder.append(CYAN).append(event.getText()).append(RESET).append(SPACE);
        } else {
            builder.append(getColor(playerNickname) != null ? getColor(playerNickname) : PURPLE).append(playerNickname).append(RESET).append(SPACE);
            builder.append(event.getText());
        }

        return builder.toString();
    }

    /**
     * Draws the start logo on the player screen.
     */
    public void drawStart() {
        updatePlayerView(printStartLogo());
    }


    /**
     * Sends the output to the playerView
     */
    private void updatePlayerView(String output) {
        System.out.println(output);
    }


    /**
     * Generates and returns a formatted help message that includes information about
     * the current player state and available commands. The message is constructed
     * by combining commands from both local and remote command registries, if available.
     *
     * @param localCommandRegistry  the local command registry containing commands specific to the local context
     * @param remoteCommandRegistry the remote command registry containing commands accessible through remote interactions
     * @param playerStateName       the current player state name used to provide context in the help message
     * @return a StringBuilder containing the formatted string of the help menu
     */
    StringBuilder printHelpMessage(CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName playerStateName) {
        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW).append("Info : ").append(playerStateName.getAction()).append(RESET).append(NEWLINE);
        builder.append(YELLOW).append("Available commands:").append(RESET).append(NEWLINE);
        builder.append(YELLOW).append("h -> help").append(RESET).append(NEWLINE);

        if (localCommandRegistry != null) {
            ArrayList<CommandDefinition> commands = localCommandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(YELLOW).append(command.getName().toString().toLowerCase(Locale.ROOT)).append(SPACE)
                        .append(command.getHints()).append(" -> ").append(command.getDescription()).append(RESET).append(NEWLINE);
            }
        }
        if (remoteCommandRegistry != null) {
            ArrayList<CommandDefinition> commands = remoteCommandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(YELLOW).append(command.getName().toString().toLowerCase(Locale.ROOT)).append(SPACE)
                        .append(command.getHints()).append(" -> ").append(command.getDescription()).append(RESET).append(NEWLINE);
            }
        }
        return builder;
    }

    private String drawErrorMessage(String string) {
        return RED + string + RESET;
    }

    String printRemainingRockets(String attributes) {
        if (LocalModel.getInstance().getGame() == null) {
            return drawErrorMessage("Rockets cannot be drawn because this game does not exist yet.");
        }

        StringBuilder builder = new StringBuilder();
        ArrayList<RocketColor> rockets = LocalModel.getInstance().getGame().getGameContextBean().getRemainingRocketColor();

        if (rockets == null) {
            builder.append(drawErrorMessage("No rockets have been created"));
        }

        if (!rockets.isEmpty()) {
            for (RocketColor rocketColor : rockets) {
                builder.append(printRocket(rocketColor));
            }
        } else {
            builder.append(drawErrorMessage("No rockets left"));
        }
        return builder.toString();
    }

    private String printRocket(RocketColor rocketColor) {
        StringBuilder builder = new StringBuilder();
        switch (rocketColor) {
            case RED -> builder.append(RED_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case BLUE -> builder.append(BLUE_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case GREEN -> builder.append(GREEN_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case YELLOW -> builder.append(YELLOW_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case null -> builder.append(CROSS_MARK).append(TAB);
        }
        return builder.toString();
    }

    private String printRocketNoTab(RocketColor rocketColor) {

        StringBuilder builder = new StringBuilder();
        switch (rocketColor) {
            case RED -> builder.append(RED_BACKGROUND).append(ROCKET).append(RESET);
            case BLUE -> builder.append(BLUE_BACKGROUND).append(ROCKET).append(RESET);
            case GREEN -> builder.append(GREEN_BACKGROUND).append(ROCKET).append(RESET);
            case YELLOW -> builder.append(YELLOW_BACKGROUND).append(ROCKET).append(RESET);
            case null -> builder.append(CROSS_MARK);
        }
        return builder.toString();

    }

    /**
     * Retrieves the rocket color associated with a specific player in the game.
     *
     * @param player the nickname of the player whose rocket color is being retrieved
     * @return the color of the player's rocket
     * or purple if the player hasn't a rocket assigned
     */
    private String getColor(String player) {
        if (LocalModel.getInstance().getGame() != null) {
            ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
            players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());
            for (Player p : players) {
                if (p.getNickname().equals(player)) {
                    if (p.getRocketColor() != null) {
                        switch (p.getRocketColor()) {
                            case RED -> {
                                return RED;
                            }
                            case BLUE -> {
                                return BLUE;
                            }
                            case GREEN -> {
                                return GREEN;
                            }
                            case YELLOW -> {
                                return YELLOW;
                            }
                        }
                    } else return PURPLE;
                }
            }
        }
        return PURPLE;
    }

    /**
     * Retrieves the rocket color associated with a specific player in the game.
     *
     * @param player the nickname of the player whose rocket color is being retrieved
     * @return the name of color of the player's rocket
     * or null if the player doesn't have a rocket assigned
     * @author Daniele Panza
     */
    private String getColorName(String player) {
        try {
            ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
            players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());
            for (Player p : players) {
                if (p.getNickname().equals(player)) {
                    if (p.getRocketColor() != null) {
                        switch (p.getRocketColor()) {
                            case RED -> {
                                return "RED";
                            }
                            case BLUE -> {
                                return "BLUE";
                            }
                            case GREEN -> {
                                return "GREEN";
                            }
                            case YELLOW -> {
                                return "YELLOW";
                            }
                        }
                    } else return null;
                }
            }
            throw new RuntimeException("Player not found when looking for rocket color name");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in retrieving rocket color name");
        }
    }

    /**
     * Creates a visual representation (in text form) of a list of the current {@link it.polimi.ingsw.model.Game.Game}'s players, their rockets and their credits.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, with the player list as desired
     * @author Alessandro Palliccia
     * @author Daniele Panza
     */
    String printPlayers(String attributes) {
        if (LocalModel.getInstance().getGame() != null) {
            try {
                ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
                players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());
                StringBuilder builder = new StringBuilder();
                for (Player player : players) {
                    builder.append(player.getNickname()).append(TAB);

                    if (player.getRocketColor() != null) {
                        builder.append(printRocket(player.getRocketColor()));
                    } else {
                        builder.append(CROSS_MARK);
                    }

                    //Mark to indicate what the nickname of the player who started this client is.
                    if (player.getNickname().equals(TUIClientController.getInstance().getNickname()))
                        builder.append(TAB).append("<-");

                    builder.append(SPACE + SPACE);
                    builder.append("Cosmic Credits: ").append(player.getCredits());
                    builder.append(NEWLINE);
                }
                return builder.toString();
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error in printing players and credits");
            }
        } else return drawErrorMessage("Can't execute this, game didn't start yet");
    }

    private String printStartLogo() {
        return "\n" + YELLOW +
                "\n" +
                " ██████╗  █████╗ ██╗      █████╗ ██╗  ██╗██╗   ██╗            \n" +
                "██╔════╝ ██╔══██╗██║     ██╔══██╗╚██╗██╔╝╚██╗ ██╔╝            \n" +
                "██║  ███╗███████║██║     ███████║ ╚███╔╝  ╚████╔╝             \n" +
                "██║   ██║██╔══██║██║     ██╔══██║ ██╔██╗   ╚██╔╝              \n" +
                "╚██████╔╝██║  ██║███████╗██║  ██║██╔╝ ██╗   ██║               \n" +
                " ╚═════╝ ╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝               \n" +
                "                                                              \n" +
                "    ████████╗██████╗ ██╗   ██╗ ██████╗██╗  ██╗███████╗██████╗ \n" +
                "    ╚══██╔══╝██╔══██╗██║   ██║██╔════╝██║ ██╔╝██╔════╝██╔══██╗\n" +
                "       ██║   ██████╔╝██║   ██║██║     █████╔╝ █████╗  ██████╔╝\n" +
                "       ██║   ██╔══██╗██║   ██║██║     ██╔═██╗ ██╔══╝  ██╔══██╗\n" +
                "       ██║   ██║  ██║╚██████╔╝╚██████╗██║  ██╗███████╗██║  ██║\n" +
                "       ╚═╝   ╚═╝  ╚═╝ ╚═════╝  ╚═════╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝\n" +
                "                                                              \n" +
                "\n" + RESET;
    }

    private String printEndLogo() {
        return "\n" +
                "\n" + YELLOW +
                "████████╗██╗  ██╗███████╗    ███████╗███╗   ██╗██████╗ \n" +
                "╚══██╔══╝██║  ██║██╔════╝    ██╔════╝████╗  ██║██╔══██╗\n" +
                "   ██║   ███████║█████╗      █████╗  ██╔██╗ ██║██║  ██║\n" +
                "   ██║   ██╔══██║██╔══╝      ██╔══╝  ██║╚██╗██║██║  ██║\n" +
                "   ██║   ██║  ██║███████╗    ███████╗██║ ╚████║██████╔╝\n" +
                "   ╚═╝   ╚═╝  ╚═╝╚══════╝    ╚══════╝╚═╝  ╚═══╝╚═════╝ \n" +
                "                                                       \n" +
                "\n" + RESET;
    }


    String printDefeated(String attributes) {
        return "\n" + RED +
                "\n" +
                "██╗   ██╗ ██████╗ ██╗   ██╗    ██╗      █████╗ ███╗   ██╗██████╗ ███████╗██████╗ \n" +
                "╚██╗ ██╔╝██╔═══██╗██║   ██║    ██║     ██╔══██╗████╗  ██║██╔══██╗██╔════╝██╔══██╗\n" +
                " ╚████╔╝ ██║   ██║██║   ██║    ██║     ███████║██╔██╗ ██║██║  ██║█████╗  ██║  ██║\n" +
                "  ╚██╔╝  ██║   ██║██║   ██║    ██║     ██╔══██║██║╚██╗██║██║  ██║██╔══╝  ██║  ██║\n" +
                "   ██║   ╚██████╔╝╚██████╔╝    ███████╗██║  ██║██║ ╚████║██████╔╝███████╗██████╔╝\n" +
                "   ╚═╝    ╚═════╝  ╚═════╝     ╚══════╝╚═╝  ╚═╝╚═╝  ╚═══╝╚═════╝ ╚══════╝╚═════╝ \n" +
                "                                                                                 \n" +
                "\n" + RESET;
    }

    private String printFinalResults() {
        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW);
        builder.append("GAME RESULTS:").append(NEWLINE).append(RESET);
        ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
        players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());
        for (Player player : players) {
            ScoreBoard scoreBoard = player.getScoreBoard();
            builder.append(player.getNickname()).append(": ").append(printRocket(player.getRocketColor())).append(NEWLINE);
            builder.append(TAB).append("Credits from adventure cards: ").
                    append(scoreBoard.getCreditsFromCards()).append(NEWLINE);
            builder.append(TAB).append("Credits from selling goods: ").
                    append(scoreBoard.getCreditsFromSelling()).append(NEWLINE);
            builder.append(TAB).append("Arrival order bonus: ").
                    append(scoreBoard.getArrivalOrderBonus()).append(NEWLINE);
            builder.append(TAB).append("Lost components: ").
                    append(scoreBoard.getLostComponents()).append(NEWLINE);
            if (scoreBoard.isWonCutestShip()) {
                builder.append(TAB).append("Won the cutest ship prize: ").append(TROPHY).append(NEWLINE);
            }
        }
        builder.append(RESET);
        return builder.toString();
    }

    String drawGood(GoodsColor goodsColor) {
        return switch (goodsColor) {
            case RED -> RED_CRATE;
            case YELLOW -> YELLOW_CRATE;
            case GREEN -> GREEN_CRATE;
            case BLUE -> BLUE_CRATE;
        };
    }

    String printEnd(String attributes) {
        StringBuilder builder = new StringBuilder(printEndLogo());
        builder.append(printFinalResults());
        return builder.toString();
    }

    String printShipAndGoodsToLoad(String attributes) {
        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);
        builder.append(printGoodsToLoad());

        return builder.toString();
    }

    String printShipAndCrewToRemove(String attributes) {
        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);
        builder.append(printCrewToRemove());

        return builder.toString();
    }

    String printShipAndGoodsToRemove(String attributes) {
        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);
        builder.append(printGoodsToRemove());

        return builder.toString();
    }

    String printShipAndBatteriesToRemove(String attributes) {
        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);
        builder.append(printBatteriesToRemove());

        return builder.toString();
    }

    /**
     * Creates a visual representation (in text form) of the ship of the caller {@link Player} and the content of theirs {@link it.polimi.ingsw.model.Player.PlayerHand}.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, representing the ship and the <code>PlayerHand</code> desired
     * @author Daniele Panza
     */
    String printShipAndHand(String attributes) {
        int subjectHeight;
        ArrayList<String> subjectAsStrings;

        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);

        subjectAsStrings = transformStringToArray(printHand(null));
        subjectHeight = subjectAsStrings.size();

        for (int j = 0; j < subjectHeight; j++) {
            builder.append(SPACE + SPACE);
            builder.append(subjectAsStrings.get(j));
            builder.append(NEWLINE);
        }

        return builder.toString();
    }

    /**
     * Creates a visual representation (in text form) of the ship of the caller {@link Player} and the {@link Card} currently being played.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, representing the ship and the <code>Card</code> desired
     * @author Daniele Panza
     */
    String printShipAndCurrentCard(String attributes) {
        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);

        ArrayList<String> currentCard = transformStringToArray(printCurrentCard(null));

        for (int j = 0; j < currentCard.size(); j++) {
            builder.append(SPACE + SPACE);
            builder.append(currentCard.get(j));
            builder.append(NEWLINE);
        }

        return builder.toString();
    }

    /**
     * Creates a visual representation (in text form) of the ship of the caller {@link Player}, the {@link Card} currently being played and the {@link Dice}s thrown.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, representing the ship, the <code>Card</code> and the <code>Dice</code> desired
     * @author Daniele Panza
     */
    String printShipAndCurrentCardAndDice(String attributes) {
        ArrayList<ArrayList<String>> cardAndDice = new ArrayList<>();

        StringBuilder builder = new StringBuilder(printShip(null));
        builder.append(NEWLINE);

        cardAndDice.add(transformStringToArray(printCurrentCard(null)));
        cardAndDice.add(transformStringToArray(printDices(null)));
        int maxHeight = findLongestArrayLength(cardAndDice);

        for (int i = 0; i < maxHeight; i++) {
            builder.append(SPACE + SPACE);
            for (int j = 0; j < cardAndDice.size(); j++) {
                if (i < cardAndDice.get(j).size()) {
                    builder.append(cardAndDice.get(j).get(i));
                } else {
                    int lineLength = findLongestLine(cardAndDice.get(j));

                    for (int k = 0; k < lineLength; k++) {
                        builder.append(SPACE);
                    }
                }
                builder.append(SPACE + SPACE);
            }
            builder.append(NEWLINE);
        }

        return builder.toString();
    }

    /**
     * Creates a visual representation (in text form) of the ship of a specific {@link Player} and their info about credits, firepower and enginepower.
     * It also includes a box containing the booked {@link ShipComponent}s, if there are any, while building the ship, and the discarded <code>ShipComponent</code>s, if there are any, during the rest of the game.
     * If the <code>attributes</code> argument is empty or null, it displays the ship and info of the <code>Player</code> who called this method.
     *
     * @param attributes the nickname of the <code>Player</code> whose ship and info needs to be represented.
     * @return a singular <code>String</code>, representing the entire ship desired and the player's info
     * @author Daniele Panza
     */
    String printShipAndInfo(String attributes) {
        if (LocalModel.getInstance().getGame() != null) {
            StringBuilder output = new StringBuilder();

            output.append(printShip(attributes));
            if (transformStringToArray(output.toString()).size() == 1) {
                return output.toString();
            }

            int playerCredits = getPlayerCredits(attributes);
            double playerFirePower = getPlayerFirePower(attributes);
            double playerEnginePower = getPlayerEnginePower(attributes);

            output.append(NEWLINE);
            output.append(SPACE + SPACE);
            output.append("Player's Cosmic Credits: ").append(playerCredits);
            output.append(NEWLINE);

            output.append(SPACE + SPACE);
            output.append("Ship's FirePower: ").append(playerFirePower);
            output.append(NEWLINE);

            output.append(SPACE + SPACE);
            output.append("Player's EnginePower: ").append(playerEnginePower);
            output.append(NEWLINE);

            output.append(SPACE + SPACE);
            output.append("Player's discard/booking pile:").append(NEWLINE);
            output.append(printDestroyedOrBookedTiles(attributes));
            output.append(NEWLINE);

            return output.toString();
        } else return drawErrorMessage("Can't execute this, game didn't start yet");
    }

    /**
     * Creates a visual representation (in text form) of the {@link Card} currently being played, if a card is being played.
     * In case no card is being played, or the game has not yet started, it returns and empty <code>String</code>.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, representing the <code>Card</code> currently being played, if a card is being played, or an empty <code>String</code> otherwise
     * @author Daniele Panza
     */
    String printCurrentCardControlled(String attributes) {
        if (LocalModel.getInstance().getGame() != null) {
            StringBuilder builder = new StringBuilder();
            ArrayList<String> currentCard = transformStringToArray(printCurrentCard(null));

            if (currentCard.size() != 1) {
                for (int j = 0; j < currentCard.size(); j++) {
                    builder.append(currentCard.get(j));
                    builder.append(NEWLINE);
                }
                return builder.toString();
            } else return "";
        } else return "";
    }

    String printBatteriesToRemove() {
        Player player = LocalModel.getInstance().getGame().getPlayerByNickname(TUIClientController.getInstance().getNickname());
        int batteriesToRemove = player.getBatteryToBeRemoved();

        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW);
        builder.append("You need to remove " + batteriesToRemove + " batteries");
        builder.append(RESET).append(NEWLINE);

        return builder.toString();
    }

    String printGoodsToLoad() {
        Player player = LocalModel.getInstance().getGame().getPlayerByNickname(TUIClientController.getInstance().getNickname());
        ArrayList<Goods> tempGoods = player.getGoodsToLoad();

        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW);
        if (tempGoods.isEmpty()) {
            builder.append("You don't have any goods to load");
            builder.append(NEWLINE);
        } else {
            builder.append("NOTE: indexes start from 1").append(NEWLINE);
            for (Goods goods : tempGoods) {
                builder.append(drawGood(goods.getColor()));
                builder.append(SPACE);
            }
            builder.append(NEWLINE);
        }
        builder.append(RESET);

        return builder.toString();
    }

    String printCrewToRemove() {
        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW);
        builder.append("You need to remove ");
        builder.append(LocalModel.getInstance().getGame().getPlayerByNickname(TUIClientController.getInstance().getNickname()).getCrewMembersToBeRemoved());
        builder.append(" crew members");
        builder.append(NEWLINE);
        builder.append(RESET);

        return builder.toString();
    }

    String printGoodsToRemove() {
        Player player = LocalModel.getInstance().getGame().getPlayerByNickname(TUIClientController.getInstance().getNickname());
        ArrayList<Goods> mostValuableGoods = player.getMostValuableGoods();

        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW);
        if (mostValuableGoods.isEmpty()) {
            builder.append("You don't have any goods to remove");
            builder.append(NEWLINE);
        } else {
            builder.append("NOTE: indexes start from 1").append(NEWLINE);
            for (Goods goods : mostValuableGoods) {
                builder.append(drawGood(goods.getColor()));
                builder.append(SPACE);
            }
            builder.append(NEWLINE);
        }
        builder.append(RESET);

        return builder.toString();
    }

    /**
     * Creates a visual representation (in text form) of the {@link it.polimi.ingsw.model.Board.FlightBoard}.
     * It also includes the dices (with the last value rolled), the {@link Card} currently being played, and the back of the next <code>Card</code>.
     * In case not all the {@link Player}s have already positioned their rocket in one of the starting spots,
     * it represents only the correct starting {@link it.polimi.ingsw.model.Board.FlightBoard}, with the already placed rockets.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, representing the {@link it.polimi.ingsw.model.Board.FlightBoard} as desired
     * @author Daniele Panza
     */
    String printComplexFlightBoard(String attributes) {
        if (LocalModel.getInstance().getGame() != null) {
            StringBuilder output = new StringBuilder();

            output.append(printFlightBoard(null));

            if (rocketsPlaced) {
                output.append(NEWLINE);

                ArrayList<ArrayList<String>> content = new ArrayList<>();
                ArrayList<String> deckTop = transformStringToArray(printDeckTop(null));
                ArrayList<String> currentCard = transformStringToArray(printCurrentCard(null));
                ArrayList<String> dices = transformStringToArray(printDices(null));

                content.add(deckTop);
                content.add(currentCard);
                content.add(dices);

                if (currentCard.size() == 1) {
                    //NON E' ANCORA STATA GIOCATA ALCUNA CARTA
                    for (int i = 0; i < deckTop.size(); i++) {
                        output.append(deckTop.get(i)).append(NEWLINE);
                    }
                } else {
                    int maxHeight = findLongestArrayLength(content);

                    for (int i = 0; i < maxHeight; i++) {
                        for (int j = 0; j < content.size(); j++) {
                            int lineLength = findLongestLine(content.get(j));

                            if (i < content.get(j).size()) {
                                output.append(content.get(j).get(i));

                                if (content.get(j).get(i).length() < lineLength) {
                                    for (int k = 0; k < lineLength - (content.get(j).get(i).length()); k++) {
                                        output.append(SPACE);
                                    }
                                }
                            } else {
                                for (int k = 0; k < lineLength; k++) {
                                    output.append(SPACE);
                                }
                            }
                            output.append(SPACE + SPACE);
                        }
                        output.append(NEWLINE);
                    }
                }
            }

            return output.toString();
        } else return drawErrorMessage("Can't execute this, game didn't start yet");
    }

    /**
     * Creates a visual representation (in text form) of the {@link it.polimi.ingsw.model.Board.FlightBoard}.
     * In case not all the {@link Player}s have already positioned their rocket in one of the starting spots,
     * it represents the correct starting {@link it.polimi.ingsw.model.Board.FlightBoard}, with the already placed rockets.
     *
     * @param attributes not used
     * @return a singular <code>String</code>, representing the useful parts of the {@link it.polimi.ingsw.model.Board.FlightBoard}
     * @author Daniele Panza
     */
    String printFlightBoard(String attributes) {
        try {
            FlightRoute flightroute = LocalModel.getInstance().getGame().getFlightRoute();
            ArrayList<Player> activePlayers = LocalModel.getInstance().getGame().getActivePlayerList();
            StringBuilder output = new StringBuilder();
            ArrayList<LightPlayer> lightPlayers = flightroute.getPlayersOrderList();

            //SE MANCANO DEI GIOCATORI A SCEGLIERE LE LORO POSIZIONI DI PARTENZA, ALLORA MOSTRO LA FLIGHBOARD INIZIALE
            if (lightPlayers.size() < activePlayers.size()) {
                rocketsPlaced = false;
                String[] rocketsInOrder = new String[4];

                //inizialmente le posizioni le considero tutte vuote
                for (int i = 0; i < rocketsInOrder.length; i++) {
                    rocketsInOrder[i] = SPACE + SPACE;
                }

                output.append(printStartingFlightBoard(LocalModel.getInstance().getGame().getIsTrial()));

                //Se ci sono dei giocatori che hanno già piazzato il razzo, allora inserisco il loro razzo dentro rocketsInOrder
                if (!lightPlayers.isEmpty()) {
                    ListIterator<LightPlayer> lightPlayerIterator = lightPlayers.listIterator(lightPlayers.size());

                    while (lightPlayerIterator.hasPrevious()) {
                        LightPlayer lightPlayer = lightPlayerIterator.previous();
                        int playerPositionInRoute = lightPlayer.getPlayerPos();

                        if (playerPositionInRoute == flightroute.getFirstStartingPos()) {
                            playerPositionInRoute = 3;
                        } else if (playerPositionInRoute == flightroute.getSecondStartingPos()) {
                            playerPositionInRoute = 2;
                        } else if (playerPositionInRoute == flightroute.getThirdStartingPos()) {
                            playerPositionInRoute = 1;
                        } else if (playerPositionInRoute == flightroute.getFourthStartingPos()) {
                            playerPositionInRoute = 0;
                        } else {
                            throw new RuntimeException("Some rocket(s) has already left while others have not yet been placed.");
                        }

                        String color = getColorName(lightPlayer.getPlayerName());
                        if (color != null) {
                            RocketColor rocketColor = RocketColor.valueOf(color);
                            rocketsInOrder[playerPositionInRoute] = printRocketNoTab(rocketColor);
                        } else {
                            throw new RuntimeException("Some player(s) doesn't have a rocket assigned");
                        }
                    }
                }

                output.append(printStartingFlightBoardRockets(LocalModel.getInstance().getGame().getIsTrial(), rocketsInOrder));

                output.append(NEWLINE).append(printPlayers(null));

                output.append(NEWLINE).append(printTimerInfo(null));
            } else if (lightPlayers.size() == activePlayers.size()) {
                //ALTRIMENTI MOSTRO LA FLIGHTBOARD CON POSIZIONI RELATIVE
                rocketsPlaced = true;

                if (!lightPlayers.isEmpty()) {
                    ArrayList<ArrayList<String>> triangles = new ArrayList<>();
                    ArrayList<ArrayList<String>> descriptions = new ArrayList<>();
                    ArrayList<Integer> positions = new ArrayList<>();
                    ListIterator<LightPlayer> lightPlayerIterator = lightPlayers.listIterator(lightPlayers.size());
                    String callerName = TUIClientController.getInstance().getNickname(); //rilevante per scrivere le distanze relative

                    while (lightPlayerIterator.hasPrevious()) {
                        LightPlayer lightPlayer = lightPlayerIterator.previous();
                        String playerColor = getColorName(lightPlayer.getPlayerName());
                        RocketColor rocketColor = RocketColor.valueOf(playerColor);
                        int playerPosition = lightPlayer.getPlayerPos();

                        //mi segno la posizione del giocatore (serve dopo, per gestire le distanze tra i triangoli)
                        positions.add(playerPosition);

                        //Costruisco il triangolo
                        triangles.add(transformStringToArray(printFlightBoardTriangle(rocketColor)));

                        //Costruisco la descrizione
                        descriptions.add(transformStringToArray(printFlightBoardPlayerDescription(lightPlayer, flightroute, callerName)));
                    }

                    for (int i = 0; i < triangles.getFirst().size(); i++) {
                        for (int j = 0; j < triangles.size(); j++) {
                            if (j == 0) {
                                for (int k = 0; k < 9; k++) {
                                    output.append(SPACE);
                                }
                            }
                            output.append(triangles.get(j).get(i));

                            if (i != 3) {
                                for (int k = 0; k < 17; k++) {
                                    output.append(SPACE);
                                }
                            } else if (j != triangles.size() - 1) {
                                if (positions.get(j + 1) > positions.get(j) + 1) {
                                    output.append(" ----  ...  ---- ");
                                } else {
                                    output.append(" --------------- ");
                                }
                            }
                        }
                        output.append(NEWLINE);
                    }

                    for (int i = 0; i < descriptions.getFirst().size(); i++) {
                        for (int j = 0; j < descriptions.size(); j++) {
                            output.append(descriptions.get(j).get(i));

                            for (int k = 0; k < 3; k++) {
                                output.append(SPACE);
                            }
                        }
                        output.append(NEWLINE);
                    }
                } else {
                    return drawErrorMessage("The flightBoard is empty");
                }
            } else {
                throw new RuntimeException("Error in printing flightBoard. There seems to be more players with rockets placed on the board, than there are active players in this game");
            }

            return output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing flightboard");
        }

        /*
        Versione iniziale (la stampo quando non tutti hanno deciso dove mettere il razzo):

        |\         |\         |\         |\         |\         |\         |\
        | \        | \        | \        | \        | \        | \        | \
        |  \       |  \       |  \       |  \       |  \       |  \       |  \
        | 4 | ---- | 3 | ---- |   | ---- | 2 | ---- |   | ---- |   | ---- | 1 |
        |  /       |  /       |  /       |  /       |  /       |  /       |  /
        | /        | /        | /        | /        | /        | /        | /
        |/         |/         |/         |/         |/         |/         |/
        E          E                     E                                E

        Versione durante il volo:
             |\                    |\                    |\                    |\
             | \                   | \                   | \                   | \
             |  \                  |  \                  |  \                  |  \
             | E | --------------- | E | ----  ...  ---- | E | ----  ...  ---- | E |
             |  /                  |  /                  |  /                  |  /
             | /                   | /                   | /                   | /
             |/                    |/                    |/                    |/
    12345678ABC12345678
           Anna                  Pippo                  Ale                  Eugenio
             4°                    3°                    2°                    1°
     2 position behind     1 position behind            You             1 position ahead
       Distance: -3            Distance: -2                              Distance: 3

    Uso lo stesso codice per le scritte centrate che ho usato negli altri metodi.
    La larghezza di riferimento deve essere di minimo 17 (la scritta più larga "x position behind").
    Ipotizzando la necessità di 1 spazio di distanza dal bordo a sx, e di 1 a dx, questo equivale a 4 trattini (----)
    e a una larghezza di 19.
    Per consentire la larghezza giusta per i ..., occorre avere distanza di 3 SPACE tra i vari blocchi da 19 caratteri delle scritte.


         */
    }

    /**
     * Creates a visual representation (in text form) of the starting {@link it.polimi.ingsw.model.Board.FlightBoard},
     * without representing the player rockets.
     * In case the <code>isTrialGame</code> argument is true, the starting {@link it.polimi.ingsw.model.Board.FlightBoard}
     * represented is the trial one.
     *
     * @param isTrialGame indicates whether the current {@link it.polimi.ingsw.model.Game.Game} is a trial one or not
     * @return a singular <code>String</code>>, representing the starting {@link it.polimi.ingsw.model.Board.FlightBoard} desired
     * @author Daniele Panza
     */
    private String printStartingFlightBoard(boolean isTrialGame) {
        if (isTrialGame) {
            return "|\\         |\\         |\\         |\\         |\\" + NEWLINE +
                    "| \\        | \\        | \\        | \\        | \\" + NEWLINE +
                    "|  \\       |  \\       |  \\       |  \\       |  \\" + NEWLINE +
                    "| 4 | ---- | 3 | ---- | 2 | ---- |   | ---- | 1 |" + NEWLINE +
                    "|  /       |  /       |  /       |  /       |  /" + NEWLINE +
                    "| /        | /        | /        | /        | /" + NEWLINE +
                    "|/         |/         |/         |/         |/" + NEWLINE;
        } else {
            return "|\\         |\\         |\\         |\\         |\\         |\\         |\\" + NEWLINE +
                    "| \\        | \\        | \\        | \\        | \\        | \\        | \\" + NEWLINE +
                    "|  \\       |  \\       |  \\       |  \\       |  \\       |  \\       |  \\" + NEWLINE +
                    "| 4 | ---- | 3 | ---- |   | ---- | 2 | ---- |   | ---- |   | ---- | 1 |" + NEWLINE +
                    "|  /       |  /       |  /       |  /       |  /       |  /       |  /" + NEWLINE +
                    "| /        | /        | /        | /        | /        | /        | /" + NEWLINE +
                    "|/         |/         |/         |/         |/         |/         |/" + NEWLINE;
        }
    }

    /**
     * Creates a visual representation (in text form) of the given player's rockets, spaced apart so that they are positioned under a spot
     * in the starting area of the {@link it.polimi.ingsw.model.Board.FlightBoard}.
     * In case the <code>isTrialGame</code> argument is true, the starting {@link it.polimi.ingsw.model.Board.FlightBoard}
     * taken as reference is the trial one.
     *
     * @param isTrialGame    indicates whether the current {@link it.polimi.ingsw.model.Game.Game} is a trial one or not
     * @param rocketsInOrder an <code>Array</code>> of <code>String</code>, each representing one of the rockets (or empty spaces)
     *                       that needs to be represented.
     * @return a singular <code>String</code>, representing the rockets, in the order desired, and with the correct spacing
     * @author Daniele Panza
     */
    private String printStartingFlightBoardRockets(boolean isTrialGame, String... rocketsInOrder) {
        StringBuilder tmpOutput = new StringBuilder();

        if (isTrialGame) {
            tmpOutput.append(rocketsInOrder[0]);

            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(rocketsInOrder[1]);

            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(rocketsInOrder[2]);

            for (int i = 0; i < 20; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(rocketsInOrder[3]);
            tmpOutput.append(NEWLINE);
        } else {
            tmpOutput.append(rocketsInOrder[0]);

            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(rocketsInOrder[1]);

            for (int i = 0; i < 20; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(rocketsInOrder[2]);

            for (int i = 0; i < 31; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(rocketsInOrder[3]);
            tmpOutput.append(NEWLINE);
        }

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of a singular, occupied, triangular spot on the {@link it.polimi.ingsw.model.Board.FlightBoard}.
     * It includes the colored rocket of a player, as if he is currently in the spot.
     *
     * @param rocketColor the color of the rocket that needs to be represented inside this spot
     * @return a singular <code>String</code>, representing the triangular spot, as desired
     * @author Daniele Panza
     */
    private String printFlightBoardTriangle(RocketColor rocketColor) {
        return "|\\   " + NEWLINE +
                "| \\  " + NEWLINE +
                "|  \\ " + NEWLINE +
                "|" + printRocketNoTab(rocketColor) + " |" + NEWLINE +
                "|  / " + NEWLINE +
                "| /  " + NEWLINE +
                "|/   " + NEWLINE;
    }

    /**
     * Creates a visual representation of the data related to a single {@link LightPlayer},
     * comparing it to the data related to the <code>LightPlayer</code> of a specific player, the caller.
     *
     * @param lightPlayer the <code>LightPlayer</code> whose data needs to be represented
     * @param flightroute the {@link FlightRoute} on which the <code>lightPlayer</code> is located
     * @param callerName  the name of the player with whom the <code>lightPlayer</code> needs to be compared
     * @return a singular <code>String</code>, representing the data requested, in the correct formatting
     * @author Daniele Panza
     */
    private String printFlightBoardPlayerDescription(LightPlayer lightPlayer, FlightRoute flightroute, String callerName) {
        String playerName = lightPlayer.getPlayerName();
        String referencePlayerName;

        if (isPlayerActive(callerName)) {
            referencePlayerName = callerName;
        } else {
            //SE IL CHIAMANTE E' FUORI DALLA PARTITA, USO COME RIFERIMENTO IL PRIMO GIOCATORE SULLA ROTTA
            referencePlayerName = flightroute.getPlayersOrderList().get(0).getPlayerName();
        }

        int referencePosition = flightroute.getPlayerActualPosition(referencePlayerName);
        int referenceRelativePosition = flightroute.getPlayerPosition(referencePlayerName);
        int playerPosition = lightPlayer.getPlayerPos();
        int playerRelativePosition = flightroute.getPlayerPosition(playerName);
        int distanceFromReference = playerPosition - referencePosition;
        int playerRelativePositionFromReference = playerRelativePosition - referenceRelativePosition; //se positivo, il player è dietro al caller, se negativo è avanti
        int maxSpaceForDescriptionLine = 19;
        StringBuilder descriptionBuilder = new StringBuilder();
        int currentLineLength;
        int spaceAvailable;

        //parto dalla prima riga, con il nome del giocatore
        currentLineLength = getStringLengthWithoutANSI(playerName);
        spaceAvailable = maxSpaceForDescriptionLine - currentLineLength;

        for (int i = 0; i < spaceAvailable / 2; i++) {
            descriptionBuilder.append(SPACE);
        }
        descriptionBuilder.append(playerName);
        for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
            descriptionBuilder.append(SPACE);
        }
        descriptionBuilder.append(NEWLINE);

        //passo alla seconda riga della descrizione, la posizione relativa agli altri (1°, 2°, ...)
        spaceAvailable = maxSpaceForDescriptionLine - 2;

        for (int i = 0; i < spaceAvailable / 2; i++) {
            descriptionBuilder.append(SPACE);
        }
        descriptionBuilder.append(playerRelativePosition).append("°");
        for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
            descriptionBuilder.append(SPACE);
        }
        descriptionBuilder.append(NEWLINE);

        if (playerRelativePositionFromReference == 0 && playerName.equals(callerName)) {
            //Sono sicuro che il player attuale è il caller, quindi ho da stampare una sola riga
            spaceAvailable = maxSpaceForDescriptionLine - 3;

            //passo alla terza riga
            for (int i = 0; i < spaceAvailable / 2; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append("You");
            for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);

            //faccio la quarta riga vuota
            for (int i = 0; i < maxSpaceForDescriptionLine; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);
        } else if (playerRelativePositionFromReference == 0 && !playerName.equals(callerName)) {
            //Sono sicuro che il chiamante non stia giocando, e che il giocatore attuale sia il punto di riferimento
            spaceAvailable = maxSpaceForDescriptionLine - 14;

            //passo alla terza riga
            for (int i = 0; i < spaceAvailable / 2; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append("Your reference");
            for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);

            //faccio la quarta riga vuota
            for (int i = 0; i < maxSpaceForDescriptionLine; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);

        } else if (playerRelativePositionFromReference > 0) {
            //il player attuale si trova indietro rispetto al caller

            //passo alla terza riga
            spaceAvailable = maxSpaceForDescriptionLine - 17;

            for (int i = 0; i < spaceAvailable / 2; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(playerRelativePositionFromReference).append(" position behind");
            for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);

            //passo alla quarta riga
            spaceAvailable = maxSpaceForDescriptionLine - 12;

            for (int i = 0; i < spaceAvailable / 2; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append("Distance: ").append(distanceFromReference);
            for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);
        } else {
            //il player attuale si trova avanti rispetto al caller

            //passo alla terza riga
            spaceAvailable = maxSpaceForDescriptionLine - 16;

            for (int i = 0; i < spaceAvailable / 2; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(playerRelativePositionFromReference * (-1)).append(" position ahead");
            for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);

            //passo alla quarta riga
            spaceAvailable = maxSpaceForDescriptionLine - 11;

            for (int i = 0; i < spaceAvailable / 2; i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append("Distance: ").append(distanceFromReference);
            for (int i = 0; i < spaceAvailable - (spaceAvailable / 2); i++) {
                descriptionBuilder.append(SPACE);
            }
            descriptionBuilder.append(NEWLINE);
        }

        return descriptionBuilder.toString();
    }

    /**
     * Creates a visual representation (in text form) of the uncovered {@link ShipComponent}s, if there are any present.
     * The tiles are draw in rows of maximum 5 at a time.
     *
     * @param attributes not used
     * @return a singular String, representing the desired <code>ShipComponent</code>s
     * @author Daniele Panza
     */
    String printUncoveredTiles(String attributes) {
        if (LocalModel.getInstance().getGame() != null) {
            StringBuilder[] output = new StringBuilder[5];
            StringBuilder finalOutput = new StringBuilder();

            try {
                ArrayList<ShipComponent> uncoveredTiles = LocalModel.getInstance().getGame().getComponentPool().getUncoveredTiles();
                if (uncoveredTiles.isEmpty()) {
                    return "There are no uncovered tiles";
                } else {
                    int numOfTiles = uncoveredTiles.size();
                    int currentTile = 0;
                    int tileSize = 23; //larghezza di una singola tile, come pensata e disegnata dal metodo printComponent()

                    while (currentTile < numOfTiles) {
                        if ((numOfTiles - currentTile) > 5) {
                            //STAMPO LE PRIME 5 IN UNA BOX SOLA
                            for (int i = 0; i < 5; i++) {
                                StringBuilder tmpOutput = new StringBuilder();
                                tmpOutput.append(printComponent(uncoveredTiles.get(currentTile)));
                                int id = Integer.parseInt(uncoveredTiles.get(currentTile).getId());

                                for (int j = 0; j < tileSize; j++) {
                                    tmpOutput.append(SPACE);
                                }
                                tmpOutput.append(NEWLINE);

                                int numberLength = getIntLength(id);
                                int totalSpace = tileSize - numberLength;

                                for (int j = 0; j < totalSpace / 2; j++) {
                                    tmpOutput.append(SPACE);
                                }
                                tmpOutput.append(id);
                                for (int j = 0; j < totalSpace - (totalSpace / 2); j++) {
                                    tmpOutput.append(SPACE);
                                }
                                tmpOutput.append(NEWLINE);

                                output[i] = tmpOutput;
                                currentTile++;
                            }

                            finalOutput.append(BoxPrinter.printSingleBigBox(output));
                            finalOutput.append(NEWLINE + NEWLINE);
                        } else {
                            //STAMPO TUTTE LE RIMANENTI. PRIMA PERO' DEVO SVUOTARE L'ARRAY
                            for (int i = 0; i < 5; i++) {
                                output[i] = null;
                            }

                            int numOfRemainingTiles = numOfTiles - currentTile;
                            for (int i = 0; i < numOfRemainingTiles; i++) {
                                StringBuilder tmpOutput = new StringBuilder();
                                tmpOutput.append(printComponent(uncoveredTiles.get(currentTile)));
                                int id = Integer.parseInt(uncoveredTiles.get(currentTile).getId());

                                for (int j = 0; j < tileSize; j++) {
                                    tmpOutput.append(SPACE);
                                }
                                tmpOutput.append(NEWLINE);

                                int numberLength = getIntLength(id);
                                int totalSpace = tileSize - numberLength;

                                for (int j = 0; j < totalSpace / 2; j++) {
                                    tmpOutput.append(SPACE);
                                }
                                tmpOutput.append(id);
                                for (int j = 0; j < totalSpace - (totalSpace / 2); j++) {
                                    tmpOutput.append(SPACE);
                                }
                                tmpOutput.append(NEWLINE);

                                output[i] = tmpOutput;
                                currentTile++;
                            }

                            finalOutput.append(BoxPrinter.printSingleBigBox(output));
                            finalOutput.append(NEWLINE + NEWLINE);
                        }
                    }

                    return finalOutput.toString();
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error in printing uncovered tiles");
            }
        } else return drawErrorMessage("Can't execute this, game didn't start yet");
    }

    /**
     * Creates a visual representation (in text form) of the {@link ShipComponent}s booked by the specified {@link Player}, if there are any,
     * or the <code>Player</code>'s <code>ShipComponent</code>s that have been destroyed.
     * The tiles are draw in rows of maximum 5 at a time.
     *
     * @param playerName the nickname of the <code>Player</code> whose booked or destroyed <code>ShipComponent</code> need to be drawn
     * @return a singular <code>String</code>, representing the desired <code>ShipComponent</code>s
     */
    private String printDestroyedOrBookedTiles(String playerName) {
        //codice analogo a printUncoveredTiles. Ricordarsi di mettere 2 SPACE prima di ogni riga, per allineare alla nave
        //bisogna controllare se il booked component viene salvato in maniera diversa
        try {
            StringBuilder[] output = new StringBuilder[5];
            StringBuilder finalOutput = new StringBuilder();
            ArrayList<Player> activePlayers = LocalModel.getInstance().getGame().getActivePlayerList();
            ArrayList<ShipComponent> tilesToBeDrawn = null;

            if (playerName == null || playerName.isEmpty()) {
                playerName = TUIClientController.getInstance().getNickname();
            }

            for (Player player : activePlayers) {
                if (player.getNickname().equals(playerName)) {
                    tilesToBeDrawn = player.getShip().getShipDiscart().getComponents();
                }
            }

            if (tilesToBeDrawn == null) {
                throw new RuntimeException("Player not found when looking for player's ship's booked/destroyed tiles");
            }

            if (tilesToBeDrawn.isEmpty()) {
                return "  the pile is currently empty";
            } else {
                int numOfTiles = tilesToBeDrawn.size();
                int currentTile = 0;
                int tileSize = 23; //larghezza di una singola tile, come pensata e disegnata dal metodo printComponent()

                while (currentTile < numOfTiles) {
                    if ((numOfTiles - currentTile) > 5) {
                        //STAMPO LE PRIME 5 IN UNA BOX SOLA
                        for (int i = 0; i < 5; i++) {
                            StringBuilder tmpOutput = new StringBuilder();
                            tmpOutput.append(printComponent(tilesToBeDrawn.get(currentTile)));
                            int id = Integer.parseInt(tilesToBeDrawn.get(currentTile).getId());

                            for (int j = 0; j < tileSize; j++) {
                                tmpOutput.append(SPACE);
                            }
                            tmpOutput.append(NEWLINE);

                            int numberLength = getIntLength(id);
                            int totalSpace = tileSize - numberLength;

                            for (int j = 0; j < totalSpace / 2; j++) {
                                tmpOutput.append(SPACE);
                            }
                            tmpOutput.append(id);
                            for (int j = 0; j < totalSpace - (totalSpace / 2); j++) {
                                tmpOutput.append(SPACE);
                            }
                            tmpOutput.append(NEWLINE);

                            output[i] = tmpOutput;
                            currentTile++;
                        }

                        finalOutput.append(BoxPrinter.printSingleBigBox(output));
                        finalOutput.append(NEWLINE + NEWLINE);
                    } else {
                        //STAMPO TUTTE LE RIMANENTI. PRIMA PERO' DEVO SVUOTARE L'ARRAY
                        for (int i = 0; i < 5; i++) {
                            output[i] = null;
                        }

                        int numOfRemainingTiles = numOfTiles - currentTile;
                        for (int i = 0; i < numOfRemainingTiles; i++) {
                            StringBuilder tmpOutput = new StringBuilder();
                            tmpOutput.append(printComponent(tilesToBeDrawn.get(currentTile)));
                            int id = Integer.parseInt(tilesToBeDrawn.get(currentTile).getId());

                            for (int j = 0; j < tileSize; j++) {
                                tmpOutput.append(SPACE);
                            }
                            tmpOutput.append(NEWLINE);

                            int numberLength = getIntLength(id);
                            int totalSpace = tileSize - numberLength;

                            for (int j = 0; j < totalSpace / 2; j++) {
                                tmpOutput.append(SPACE);
                            }
                            tmpOutput.append(id);
                            for (int j = 0; j < totalSpace - (totalSpace / 2); j++) {
                                tmpOutput.append(SPACE);
                            }
                            tmpOutput.append(NEWLINE);

                            output[i] = tmpOutput;
                            currentTile++;
                        }

                        finalOutput.append(BoxPrinter.printSingleBigBox(output));
                        finalOutput.append(NEWLINE + NEWLINE);
                    }
                }

                return finalOutput.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing booked/destroyed tiles");
        }
    }

    /**
     * Creates a visual representation (in text form) of the back of the first {@link Card} of the {@link Deck} of the current {@link it.polimi.ingsw.model.Game.Game},
     * and a line of info about the number of <code>Card</code>s present in the <code>Deck</code>.
     *
     * @param attributes not used
     * @return a singular String, representing the desired <code>Card</code>'s back
     * @author Daniele Panza
     */
    String printDeckTop(String attributes) {
        try {
            Deck deckToBeShown = LocalModel.getInstance().getGame().getFlightBoard().getGameDeck();
            Card topCard;
            StringBuilder output = new StringBuilder();

            if (deckToBeShown.getCards() != null && !deckToBeShown.getCards().isEmpty()) {
                topCard = deckToBeShown.getCards().getFirst();
            } else {
                throw new RuntimeException("The deck is empty");
            }

            switch (topCard.getLevel()) {
                case ONE:
                    output.append(
                            " _______________ " + NEWLINE +
                                    "/               \\" + NEWLINE +
                                    "|     _____     |" + NEWLINE +
                                    "|      | |      |" + NEWLINE +
                                    "|      | |      |" + NEWLINE +
                                    "|     _|_|_     |" + NEWLINE +
                                    "|               |" + NEWLINE +
                                    "\\_______________/" + NEWLINE);
                    break;
                case TWO:
                    output.append(
                            " _______________ " + NEWLINE +
                                    "/               \\" + NEWLINE +
                                    "|  _____ _____  |" + NEWLINE +
                                    "|   | |   | |   |" + NEWLINE +
                                    "|   | |   | |   |" + NEWLINE +
                                    "|  _|_|_ _|_|_  |" + NEWLINE +
                                    "|               |" + NEWLINE +
                                    "\\_______________/" + NEWLINE);
                    break;
                default:
                    throw new RuntimeException("Unexpected card level");
            }

            output.append("Cards in the deck: ");
            output.append(printDeckInfo(null));

            return output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing deckTop");
        }
        /*

         _______________
        /               \
        |     _____     |
        |      | |      |
        |      | |      |
        |     _|_|_     |
        |               |
        \_______________/

         _______________
        /               \
        |  _____ _____  |
        |   | |   | |   |
        |   | |   | |   |
        |  _|_|_ _|_|_  |
        |               |
        \_______________/
         */
    }

    /**
     * Calculates the number of remaining {@link Card}s in the {@link Deck} of the current {@link it.polimi.ingsw.model.Game.Game} and returns this info,
     * alongside the number of total cards available in the <code>Deck</code>.
     *
     * @param attributes not used
     * @return a <code>String</code> with the info of remaining <code>Card</code>s and total <code>Card</code>s displayed as a ratio
     */
    private String printDeckInfo(String attributes) {
        try {
            Deck deck = LocalModel.getInstance().getGame().getFlightBoard().getGameDeck();
            int currentNumOfCards = deck.getCards().size();
            int maxNumOfCards;
            StringBuilder output = new StringBuilder();

            if (LocalModel.getInstance().getGame().getFlightBoard().getIsTrialRunFlightBoard()) {
                maxNumOfCards = 8;
            } else {
                maxNumOfCards = 12;
            }

            output.append(maxNumOfCards).append("/").append(currentNumOfCards);
            output.append(NEWLINE);

            return output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing deckInfo");
        }
    }

    /**
     * Creates a visual representation (in text form) of the faces of the {@link it.polimi.ingsw.model.Game.Game}'s {@link Dice}s.
     *
     * @param attributes not used
     * @return a singular String, representing the face of the two <code>Dice</code>s
     * @author Daniele Panza
     */
    String printDices(String attributes) {
        try {
            Dice dice = LocalModel.getInstance().getGame().getFlightBoard().getDice();
            ConcreteDice firstDice = dice.getFirstDice();
            ConcreteDice secondDice = dice.getSecondDice();
            StringBuilder output = new StringBuilder();
            ArrayList<ArrayList<String>> dices = new ArrayList<>();

            dices.add(transformStringToArray(printSingleDice(firstDice.getValue())));
            dices.add(transformStringToArray(printSingleDice(secondDice.getValue())));

            for (int i = 0; i < dices.getFirst().size(); i++) {
                for (int j = 0; j < dices.size(); j++) {
                    output.append(dices.get(j).get(i)).append(SPACE + SPACE);
                }
                output.append(NEWLINE);
            }

            return output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing dices");
        }
    }

    /**
     * Creates a visual representation (in text form) of a face of a Dice.
     *
     * @param value the number that came up on the Dice
     * @return a singular String, representing the face of the Dice
     * @author Daniele Panza
     */
    private String printSingleDice(int value) {
        switch (value) {
            case 1:
                return " _____________ " + NEWLINE +
                        "|             |" + NEWLINE +
                        "|             |" + NEWLINE +
                        "|      ●      |" + NEWLINE +
                        "|             |" + NEWLINE +
                        "|_____________|" + NEWLINE;
            case 2:
                return " _____________ " + NEWLINE +
                        "|             |" + NEWLINE +
                        "|    ●        |" + NEWLINE +
                        "|             |" + NEWLINE +
                        "|        ●    |" + NEWLINE +
                        "|_____________|" + NEWLINE;
            case 3:
                return " _____________ " + NEWLINE +
                        "|             |" + NEWLINE +
                        "|    ●        |" + NEWLINE +
                        "|      ●      |" + NEWLINE +
                        "|        ●    |" + NEWLINE +
                        "|_____________|" + NEWLINE;
            case 4:
                return " _____________ " + NEWLINE +
                        "|             |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|             |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|_____________|" + NEWLINE;
            case 5:
                return " _____________ " + NEWLINE +
                        "|             |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|      ●      |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|_____________|" + NEWLINE;
            case 6:
                return " _____________ " + NEWLINE +
                        "|             |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|    ●   ●    |" + NEWLINE +
                        "|_____________|" + NEWLINE;
            default:
                throw new RuntimeException("Impossible dice number");
        }

        /*
         _____________
        |             |
        |             |
        |      ●      |
        |             |
        |_____________|

         _____________
        |             |
        |    ●        |
        |             |
        |        ●    |
        |_____________|

         _____________
        |             |
        |    ●        |
        |      ●      |
        |        ●    |
        |_____________|

         _____________
        |             |
        |    ●   ●    |
        |             |
        |    ●   ●    |
        |_____________|

         _____________
        |             |
        |    ●   ●    |
        |      ●      |
        |    ●   ●    |
        |_____________|

         _____________
        |             |
        |    ●   ●    |
        |    ●   ●    |
        |    ●   ●    |
        |_____________|
         */
    }

    /**
     * Checks the current timer position, and produces a properly formatted prompt string with this information.
     *
     * @param attributes not used
     * @return the information about the current timer position, as a <code>String</code> intended to be read by the player
     */
    private String printTimerInfo(String attributes) {
        try {
            StringBuilder output = new StringBuilder();
            int timerPosition = LocalModel.getInstance().getGame().getGameContextBean().getCurrentTimerPosition();

            if (timerPosition > 0) {
                output.append("The timer is currently placed in position ").append(timerPosition);
            } else {
                output.append("The timer has not started yet");
            }
            output.append(NEWLINE);

            return output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing timer info");
        }
    }

    /**
     * Creates a visual representation (in text form) of the ship of a specific {@link Player}.
     * If the <code>attributes</code> argument is empty or null, it displays the ship of the <code>Player</code> who called this method.
     *
     * @param attributes the nickname of the <code>Player</code> whose ship needs to be represented.
     * @return a singular <code>String</code>, representing the entire ship desired
     * @author Daniele Panza
     */
    String printShip(String attributes) {
        try {
            ArrayList<Player> playerList = LocalModel.getInstance().getGame().getActivePlayerList();
            String playerName;

            if (attributes == null || attributes.isEmpty()) {
                playerName = TUIClientController.getInstance().getNickname();
            } else {
                playerName = attributes;
            }

            for (Player player : playerList) {
                if (player.getNickname().equals(playerName)) {
                    return printShipGrid(player.getShip().getShipGrid());
                }
            }
            return drawErrorMessage("Player not found when looking for player ship");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing ship");
        }
    }

    /**
     * Creates a visual representation (in text form) of a specific ship grid.
     *
     * @param shipToBePrinted the <code>ShipGrid</code> that needs to be represented
     * @return a singular String, representing the entire ship grid desired
     * @throws InvalidIndexException if it tries to draw a square of the board outside the board limits
     * @author Daniele Panza
     */
    private String printShipGrid(ShipGrid shipToBePrinted) throws InvalidIndexException {
        int height = 5;
        StringBuilder finalOutput = new StringBuilder();

        //STAMPO GLI INDICI SOPRA
        finalOutput.append(SPACE + SPACE); //offset per via degli indici laterali
        for (int i = 4; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(i);
            for (int j = 0; j < 11; j++) {
                finalOutput.append(SPACE);
            }
        }
        finalOutput.append(NEWLINE);


        for (int i = 0; i < height; i++) {
            //STAMPO UNA RIGA DELLA GRIGLIA
            finalOutput.append(printShipGridLine(shipToBePrinted, i));
        }

        return finalOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of a specific line of a specific ship grid.
     *
     * @param shipToBePrinted the <code>ShipGrid</code> whose line needs to be represented
     * @param lineNumber      the index of the line of the <code>ShipGrid</code>
     * @return a singular String, representing the desired line of the specified ship grid
     * @throws InvalidIndexException if it tries to draw a square of the board outside the board limits
     * @author Daniele Panza
     */
    private String printShipGridLine(ShipGrid shipToBePrinted, int lineNumber) throws InvalidIndexException {
        int width = 7;
        int squareHeight = 8;
        StringBuilder tmpOutput = new StringBuilder();
        ArrayList<Optional<ShipComponent>> line = shipToBePrinted.getConfiguration().get(lineNumber);
        ArrayList<ArrayList<String>> lineAsMultipleStrings = new ArrayList<>();

        for (int i = 0; i < width; i++) {
            if (line.get(i).isPresent()) {
                String componentAsString = printComponent(line.get(i).get());
                ArrayList<String> componentAsMultipleStrings = transformStringToArray(componentAsString);
                lineAsMultipleStrings.add(componentAsMultipleStrings);
            } else {
                Coordinates coordinatesToBeChecked = new Coordinates(i, lineNumber);
                String emptySquareAsString = printEmptyGridSquare(shipToBePrinted.isCoordinateLegal(coordinatesToBeChecked));
                ArrayList<String> squareAsMultipleStrings = transformStringToArray(emptySquareAsString);
                lineAsMultipleStrings.add(squareAsMultipleStrings);
            }
        }

        for (int j = 0; j < squareHeight; j++) {
            if (j == 4) {
                tmpOutput.append(lineNumber + 5).append(SPACE);
            } else {
                tmpOutput.append(SPACE + SPACE);
            }
            for (int i = 0; i < width; i++) {
                tmpOutput.append(lineAsMultipleStrings.get(i).get(j));
            }
            tmpOutput.append(NEWLINE);
        }

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of a generic empty square of a ship grid.
     * In case the <code>isLegal</code> argument is false, the square created also has a big red X in the center.
     *
     * @param isLegal indicates whether it is allowed to insert a {@link ShipComponent} on this square or not
     * @return a singular String, representing an empty square of a ship grid
     * @author Daniele Panza
     */
    private String printEmptyGridSquare(boolean isLegal) {
        if (isLegal) {
            return " _____________________ " + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|_____________________|" + NEWLINE;
        } else {
            return " _____________________ " + NEWLINE +
                    "|                     |" + NEWLINE +
                    "|        " + RED + BACKSLASH + "   " + SLASH + RESET + "        |" + NEWLINE +
                    "|         " + RED + BACKSLASH + SPACE + SLASH + RESET + "         |" + NEWLINE +
                    "|          " + RED + "X" + RESET + "          |" + NEWLINE +
                    "|         " + RED + SLASH + SPACE + BACKSLASH + RESET + "         |" + NEWLINE +
                    "|        " + RED + SLASH + "   " + BACKSLASH + RESET + "        |" + NEWLINE +
                    "|_____________________|" + NEWLINE;
        }

        /*

        StringBuilder tmpOutput = new StringBuilder();
        int width = 21;
        int height = 8;




        //stampo la prima riga, uguale in entrambe le situazioni
        tmpOutput.append(printLine1());

        //stampo la seconda riga, uguale in entrambe le situazioni
        tmpOutput.append(VERTICAL_LINE);
        for (int i = 0; i < width; i++) {
            tmpOutput.append(SPACE);
        }
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        //stampo le altre righe, che variano se la coordinata in cui va inserito questo riquadro è proibita o meno
        if (isLegal) {
            for (int i = 2; i < height - 1; i++) {
                tmpOutput.append(VERTICAL_LINE);
                for (int j = 0; j < width; j++) {
                    tmpOutput.append(SPACE);
                }
                tmpOutput.append(VERTICAL_LINE).append(NEWLINE);
            }
        } else {
            //stampo la riga 3
            tmpOutput.append(VERTICAL_LINE);
            for (int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + BACKSLASH + RESET);
            for (int i = 0; i < 3; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + SLASH + RESET);
            for (int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 4
            tmpOutput.append(VERTICAL_LINE);
            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + BACKSLASH + RESET);
            tmpOutput.append(SPACE);
            tmpOutput.append(RED + SLASH + RESET);
            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 5
            tmpOutput.append(VERTICAL_LINE);
            for (int i = 0; i < 10; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + "X" + RESET);
            for (int i = 0; i < 10; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 6
            tmpOutput.append(VERTICAL_LINE);
            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + SLASH + RESET);
            tmpOutput.append(SPACE);
            tmpOutput.append(RED + BACKSLASH + RESET);
            for (int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 7
            tmpOutput.append(VERTICAL_LINE);
            for (int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + SLASH + RESET);
            for (int i = 0; i < 3; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + BACKSLASH + RESET);
            for (int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);
        }

        //stampo l'ottava riga, uguale in entrambe le situazioni
        tmpOutput.append(VERTICAL_LINE);
        for (int i = 0; i < width; i++) {
            tmpOutput.append(UNDERLINE);
        }
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();

         */
    }

    /**
     * Creates a visual representation (in text form) of what is currently in the caller's {@link it.polimi.ingsw.model.Player.PlayerHand}.
     *
     * @param attributes non used? (VA DECISO CON ALE COSA SCRIVERE QUA)
     * @return a singular <code>String</code>, representing the {@link Deck} or the {@link ShipComponent} that is currently in the caller's <code>PlayerHand</code>;
     * or an error message, in case the caller's <code>PlayerHand</code> is empty
     * @author Daniele Panza
     */
    String printHand(String attributes) {
        try {
            String callerName = TUIClientController.getInstance().getNickname();
            ArrayList<Player> playerList = LocalModel.getInstance().getGame().getActivePlayerList();
            for (Player player : playerList) {
                if (player.getNickname().equals(callerName)) {
                    if (player.getPlayerHand().getCurrentTile().isPresent()) {
                        return printComponent(player.getPlayerHand().getCurrentTile().get());
                    } else if (player.getPlayerHand().getWatchedSmallDeck().isPresent()) {
                        return printDeck(player.getPlayerHand().getWatchedSmallDeck().get());
                    } else {
                        return drawErrorMessage("Your hand is empty");
                    }
                }
            }
            throw new RuntimeException("Player not found when looking for player hand");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in printing player hand");
        }
    }

    /**
     * Creates a visual representation (in text form) of a specific {@link Card}.
     *
     * @param cardToBePrinted the <code>Card</code> that needs to be represented
     * @return a singular String, representing the desired <code>Card</code>
     * @author Daniele Panza
     */
    private String printSpecificCard(Card cardToBePrinted) {
        PrintVisitor printVisitor = new PrintVisitor();
        int maxLineLength = 0;
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> cardContent;
        int currentLineLength;
        int totalSpace;

        cardToBePrinted.accept(printVisitor);
        cardContent = printVisitor.getAttributes();

        //calcolo la larghezza massima della carta
        maxLineLength = findLongestLine(cardContent);
        maxLineLength = maxLineLength + 4;

        //creo le righe una per volta, e le inserisco in fila dentro lo StringBuilder
        finalOutput.append(SPACE);
        for (int i = 0; i < maxLineLength; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(SPACE).append(NEWLINE);

        finalOutput.append(SLASH);
        for (int i = 0; i < maxLineLength; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(BACKSLASH).append(NEWLINE);

        finalOutput.append(VERTICAL_LINE);
        currentLineLength = getStringLengthWithoutANSI(cardContent.getFirst());
        totalSpace = maxLineLength - currentLineLength;
        for (int i = 0; i < totalSpace / 2; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(cardContent.getFirst());
        for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(VERTICAL_LINE);
        finalOutput.append(NEWLINE);

        finalOutput.append(VERTICAL_LINE);
        for (int i = 0; i < maxLineLength; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(VERTICAL_LINE);
        finalOutput.append(NEWLINE);

        for (int i = 1; i < cardContent.size(); i++) {
            String currentLine = cardContent.get(i);
            currentLineLength = getStringLengthWithoutANSI(currentLine);
            totalSpace = maxLineLength - currentLineLength;
            finalOutput.append(VERTICAL_LINE);

            for (int j = 0; j < totalSpace / 2; j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(cardContent.get(i));
            for (int j = 0; j < totalSpace - (totalSpace / 2); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(VERTICAL_LINE);
            finalOutput.append(NEWLINE);
        }

        finalOutput.append(BACKSLASH);
        for (int i = 0; i < maxLineLength; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(SLASH).append(NEWLINE);

        return finalOutput.toString();


        /*
        riferimento:

        Il senso è:
        nome carta
        giorni persi
        requisiti
        potenziali perdite
        potenziali vincite


        Il trucco dovrebbe essere il seguente:

        Scrivo il contenuto delle stringhe che devo stampare
        Trovo quella più lunga.
        A lei aggiungo |, 2 spazi, la stringa, 2 spazi, |
        Conto il numero di caratteri di questa stringa costruita.
        Uso questa info per creare le altre righe (in base alle regole che avevo scritto e che sono andate cancellate)

        Potrei semplicemente trovare la riga più lunga, tramite un ciclo for?


        Adesso provo a scrivere tutte le possibili righe, tramite l'uso di esempi di output

        (Lettera singola sta al posto di una emoji)
         _________________________
        /                         \
        |    ABANDONED STATION    |
        |                         |
        | Lost travel days: 1  |
        | Crewmembers required: 5 |
        |  Available goods: C C   |
        \_________________________/

         _____________________________
        /                             \
        |           SLAVERS           |
        |                             |
        |   Lost travel days: 1    |
        | Cannon strength required: 6 |
        |   Lost crewmembers: 3    |
        |     Available credits: 5     |
        \_____________________________/

         ________________________
        /                        \
        |        PLANETS         |
        |                        |
        | Lost travel days: 3 |
        |      P: C C C C C      |
        |        P: C C C        |
        |       P: C C C C       |
        |         P: C C         |
        \________________________/

         _____________________________
        /                             \
        |          SMUGGLERS          |
        |                             |
        |   Lost travel days: 1    |
        | Cannon strength required: 8 |
        |      Lost goods: 3       |
        |   Available goods: C C C    |
        \_____________________________/

         _____________________________
        /                             \
        |           PIRATES           |
        |                             |
        |   Lost travel days: 1    |
        | Cannon strength required: 5 |
        |       Incoming shots:       |
        |         Top: F F F          |
        |     Available credits: 4     |
        \_____________________________/

         ________________________
        /                        \
        |     ABANDONED SHIP     |
        |                        |
        | Lost travel days: 1 |
        | Lost crewmembers: 4 |
        |  Available credits: 6   |
        \________________________/

         ____________
        /            \
        | OPEN SPACE |
        |            |
        \____________/

         __________
        /          \
        | EPIDEMIC |
        |          |
        \__________/

         __________
        /          \
        | STARDUST |
        |          |
        \__________/

         ______________
        /              \
        | METEOR SWARM |
        |   Top: M M   |
        | Left: M M M  |
        \______________/

        Per la pioggia di meteore è rilevante capire come vengono distribuite dentro la List nella classe MeteorCard, per poterle mostrare a schermo nel giusto ordine
        Discorso analogo per i proiettili dei pirati e della combat zone
         ______________________________________
        /                                      \
        |             COMBAT ZONE              |
        |                                      |
        | First criterion: fewest crewmembers  |
        |  First penalty: 3 travel days lost   |
        | Second criterion: lowest enginepower |
        |  Second penalty: 2 crewmembers lost  |
        |  Third criterion: lowest firepower   |
        |   Third penalty: 2 shots incoming    |
        |             Bottom: F F              |
        \______________________________________/




         */
    }

    /**
     * Creates a visual representation (in text form) of the {@link Card} currently being played.
     *
     * @param attributes part of the interface
     * @return a singular String, representing the <code>Card</code> currently being played
     * @author Daniele Panza
     */
    String printCurrentCard(String attributes) {
        if (LocalModel.getInstance().getGame().getGameContextBean().getCurrentCard() != null) {
            try {
                Card cardToBePrinted = LocalModel.getInstance().getGame().getGameContextBean().getCurrentCard();
                return printSpecificCard(cardToBePrinted);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error in printing current card");
            }
        } else return drawErrorMessage("There are no cards currently being played");
    }

    /**
     * Creates a visual representation (in text form) of a specific {@link Deck}.
     *
     * @param deckToBePrinted the <code>Deck</code> that needs to be represented
     * @return a singular String, representing the desired <code>Deck</code> as a group of {@link Card}
     * @author Daniele Panza
     */
    private String printDeck(Deck deckToBePrinted) {
        ArrayList<ArrayList<String>> cards = new ArrayList<>();
        ArrayList<Integer> maxLineLengths = new ArrayList<>();
        ArrayList<Integer> maxCardHeights = new ArrayList<>();
        StringBuilder finalOutput = new StringBuilder();
        int maxHeightIndex = 0;

        for (Card currentCard : deckToBePrinted.getCards()) {
            String cardAsString = printSpecificCard(currentCard);
            ArrayList<String> cardAsMultipleString = transformStringToArray(cardAsString);
            cards.add(cardAsMultipleString);
        }

        //calcolo la larghezza delle singole carte
        for (ArrayList<String> card : cards) {
            maxLineLengths.add(getStringLengthWithoutANSI(card.getFirst()));
        }

        //calcolo l'altezza delle singole carte (in numero di righe)
        for (ArrayList<String> card : cards) {
            maxCardHeights.add(card.size());
        }

        //calcolo l'indice della carta con più righe
        for (int i = 0; i < cards.size(); i++) {
            if (maxCardHeights.get(i) > maxCardHeights.get(maxHeightIndex)) {
                maxHeightIndex = i;
            }
        }

        for (int j = 0; j < maxCardHeights.get(maxHeightIndex); j++) {
            for (int i = 0; i < cards.size(); i++) {
                if (j >= maxCardHeights.get(i)) {
                    for (int k = 0; k < maxLineLengths.get(i); k++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    finalOutput.append(cards.get(i).get(j));
                }
                finalOutput.append(SPACE + SPACE);
            }
            finalOutput.append(NEWLINE);
        }

        return finalOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the desired <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printComponent(ShipComponent component) {
        StringBuilder finalOutput = new StringBuilder();

        finalOutput.append(printLine1());

        finalOutput.append(printLine2(component));

        finalOutput.append(printLine3(component));

        finalOutput.append(printLine4(component));

        finalOutput.append(printLine5(component));

        finalOutput.append(printLine6(component));

        finalOutput.append(printLine7(component));

        finalOutput.append(printLine8(component));

        return finalOutput.toString();


        /*
        I riquadri vanno fatti grandi uguali di dimensione, in modo che siano compatibili con la griglia della ship poi.

        Ogni nome viene scritto in un colore diverso.

        I tipi sono:                                    colore:

        Brown
        Life Support
        System                                          Marrone (Giallo)

        Purple
        Life Support
        System                                          Viola

        Battery
        Component                                       Verde
        E

        Cabin                                           Bianco
        E

        Engine                                          Giallo
        Cannon                                          Rosa (Viola)
        Double Engine                                   Giallo
        Double Cannon                                   Rosa (Viola)
        Cargo Hold                                      Azzurro (Ciano)
        E

        Special
        Cargo Hold                                      Rosso
        E

        Shield
        Generator                                       Verde

        Structural
        Module                                          Bianco

        Posso provare ad integrare delle emoji per renderli più facilmente riconoscibili.
        Mentre per i connettori vorrei provare a fare text art

        esempi di come disegnare i vari connettori sui vari lati (non sono componenti effettivamente realizzabili)

______________________________________________________________________________________________________________________________________________________________________

larghezza massima 166. Diviso 7, sono 23 caratteri per ogni riquadro, inclusi i bordi. Esclusi i bordi, 21 caratteri dentro.
Togliendo 2 caratteri da ogni lato per il minimo disegno dei connettori vari, sono 17 caratteri interni. Togliendo 1 altro carattere di padding a lato (per staccare contenuto da connettori), sono 15 caratteri per le scritte interne.

         _____________________
        |    ||   | |   ||    |
        |==                 ==|
        |       Purple        |
        |==  Life Support   ==|
        |       System        |
        |==                 ==|
        |____||___|_|___||____|

         _____________________
        |        \___/        |
        |                     |
        |\                   /|
        | |     Engine      | |
        |/                   \|
        |         ___         |
        |________/___\________|

         _____________________
        |\    \___/ \___/    /|
        | |                 | |
        |/                   \|
        |\   Double Engine   /|
        | |                 | |
        |/     ___   ___     \|
        |_____/___\_/___\_____|

         _____________________
        |          O          |
        |         | |         |
        |                     |
        |O=     Cannon      =O|
        |                     |
        |         | |         |
        |__________O__________|

         _____________________
        |       O     O       |
        |      | |   | |      |
        |O=                 =O|
        |    Double Cannon    |
        |O=                 =O|
        |      | |   | |      |
        |_______O_____O_______|

         _____________________
        |                     |
        |    _____________    |
        |  |               |  |
        |  |    Shield     |  |
        |  |               |  |
        |  | _____________ |  |
        |_____________________|

         _____________________
        |                     |
        |                     |
        |                     |
        |                     |
        |                     |
        |                     |
        |_____________________|

         _____________________
        |                     |
        |        \   /        |
        |         \ /         |
        |          X          |
        |         / \         |
        |        /   \        |
        |_____________________|

         */
    }

    /**
     * Creates a visual representation (in text form) of the first line of a generic {@link ShipComponent}.
     *
     * @return a singular String, representing the first line of a generic <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine1() {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;

        //costruisco la prima riga, che è uguale per tutti i componenti, e per tutti i Side
        tmpOutput.append(SPACE);
        for (int i = 0; i < length; i++) {
            tmpOutput.append(UNDERLINE);
        }
        tmpOutput.append(SPACE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the second line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the second line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine2(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;
        Side north = component.getNorth();
        Side east = component.getEast();
        Side west = component.getWest();

        //inizio a costruire la seconda riga
        tmpOutput.append(VERTICAL_LINE);

        //Gli unici Side laterali che vengono anche disegnati sulla prima riga sono il "dietro" dei motori doppi
        if (west.getType() == SideType.ENGINE_BACK && component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
            tmpOutput.append(YELLOW + BACKSLASH + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //disegno il resto della seconda riga, che varia in base a quale sia il Side north
        switch (north.getType()) {
            case SMOOTH:
                for (int i = 1; i < length - 1; i++) {
                    tmpOutput.append(SPACE);
                }
                break;
            case SINGLE_CONNECTOR:
                for (int i = 0; i < 8; i++) {
                    tmpOutput.append(SPACE);
                }

                tmpOutput.append(VERTICAL_LINE + SPACE + VERTICAL_LINE);

                for (int i = 0; i < 8; i++) {
                    tmpOutput.append(SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(SPACE);
                }

                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 9; i++) {
                    tmpOutput.append(SPACE);
                }

                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(SPACE);
                }
                break;
            case UNIVERSAL_CONNECTOR:
                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(SPACE);
                }

                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(SPACE);
                }

                tmpOutput.append(VERTICAL_LINE + SPACE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(SPACE);
                }

                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    for (int i = 0; i < 6; i++) {
                        tmpOutput.append(SPACE);
                    }

                    tmpOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 5; i++) {
                        tmpOutput.append(SPACE);
                    }

                    tmpOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 6; i++) {
                        tmpOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }

                    for (int i = 0; i < 9; i++) {
                        tmpOutput.append(SPACE);
                    }

                    tmpOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 9; i++) {
                        tmpOutput.append(SPACE);
                    }
                }
                break;
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    for (int i = 0; i < 4; i++) {
                        tmpOutput.append(SPACE);
                    }

                    tmpOutput.append(YELLOW + BACKSLASH);
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                    tmpOutput.append(SLASH + RESET + SPACE);

                    tmpOutput.append(YELLOW + BACKSLASH);
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                    tmpOutput.append(SLASH + RESET);

                    for (int i = 0; i < 4; i++) {
                        tmpOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }

                    for (int i = 0; i < 7; i++) {
                        tmpOutput.append(SPACE);
                    }

                    tmpOutput.append(YELLOW + BACKSLASH);
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                    tmpOutput.append(SLASH + RESET);

                    for (int i = 0; i < 7; i++) {
                        tmpOutput.append(SPACE);
                    }
                }
                break;
        }

        if (east.getType() == SideType.ENGINE_BACK && component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
            tmpOutput.append(YELLOW + SLASH + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the third line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the third line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine3(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;
        Side north = component.getNorth();
        Side east = component.getEast();
        Side west = component.getWest();

        //passo a costruire la terza riga
        tmpOutput.append(VERTICAL_LINE);

        //continuo a costruirla passando ai primi 2 caratteri, che dipendono dal Side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //passo a costruire la parte centrale della terza riga, che si basa sul Side north (e sull'eventuale lato protetto dallo scudo)
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.TOP)) {
            for (int i = 0; i < 2; i++) {
                tmpOutput.append(SPACE);
            }

            for (int i = 4; i < length - 4; i++) {
                tmpOutput.append(GREEN + UNDERLINE + RESET);
            }

            for (int i = 0; i < 2; i++) {
                tmpOutput.append(SPACE);
            }
        } else {
            switch (north.getType()) {
                case CANNON_HEAD:
                    if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                        for (int i = 0; i < 4; i++) {
                            tmpOutput.append(SPACE);
                        }

                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);
                        tmpOutput.append(SPACE);
                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }

                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);
                        tmpOutput.append(SPACE);
                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);

                        for (int i = 0; i < 4; i++) {
                            tmpOutput.append(SPACE);
                        }
                    } else {
                        if (component.getLoadType() != LoadType.CANNON) {
                            throw new RuntimeException("Cannon component expected");
                        }

                        for (int i = 0; i < 7; i++) {
                            tmpOutput.append(SPACE);
                        }

                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);
                        tmpOutput.append(SPACE);
                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);

                        for (int i = 0; i < 7; i++) {
                            tmpOutput.append(SPACE);
                        }
                    }
                    break;
                default:
                    for (int i = 2; i < length - 2; i++) {
                        tmpOutput.append(SPACE);
                    }
                    break;
            }
        }

        //continuo a costruire la terza riga passando agli ultimi 2 caratteri (escluso il bordo), che dipendono dal Side east
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the fourth line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the fourth line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine4(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        PrintVisitor printVisitor = new PrintVisitor();
        ArrayList<String> finalAttributes = new ArrayList<>();
        int currentLineLength;
        int totalSpace;
        int length = 21;
        Side east = component.getEast();
        Side west = component.getWest();

        component.accept(printVisitor);
        finalAttributes = printVisitor.getAttributes();

        //passo a costruire la quarta riga
        tmpOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul Side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(YELLOW + SLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(YELLOW + BACKSLASH + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    tmpOutput.append(YELLOW + "O" + RESET + PURPLE + EQUAL + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //passo allo scudo LEFT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        if (finalAttributes.size() == 3) {
            currentLineLength = getStringLengthWithoutANSI(finalAttributes.getFirst());
            totalSpace = (length - 6) - currentLineLength;

            for (int i = 0; i < totalSpace / 2; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(finalAttributes.getFirst());

            for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
                tmpOutput.append(SPACE);
            }
        } else {
            for (int i = 3; i < length - 3; i++) {
                tmpOutput.append(SPACE);
            }
        }

        //passo allo scudo RIGHT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + YELLOW + SLASH + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    tmpOutput.append(PURPLE + EQUAL + RESET + YELLOW + "O" + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the fifth line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the fifth line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine5(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        PrintVisitor printVisitor = new PrintVisitor();
        ArrayList<String> finalAttributes = new ArrayList<>();
        int currentLineLength;
        int totalSpace;
        int length = 21;
        int currentLineCounter = 0;
        Side east = component.getEast();
        Side west = component.getWest();

        component.accept(printVisitor);
        finalAttributes = printVisitor.getAttributes();

        //passo a costruire la quinta riga
        tmpOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(YELLOW + BACKSLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    tmpOutput.append(SPACE + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    tmpOutput.append(YELLOW + "O" + RESET + PURPLE + EQUAL + RESET);
                }
                break;
            case SINGLE_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //passo allo scudo LEFT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        if (finalAttributes.size() == 3) {
            currentLineCounter = 1;
        }

        currentLineLength = getStringLengthWithoutANSI(finalAttributes.get(currentLineCounter));
        totalSpace = (length - 6) - currentLineLength;

        for (int i = 0; i < totalSpace / 2; i++) {
            tmpOutput.append(SPACE);
        }

        tmpOutput.append(finalAttributes.get(currentLineCounter));

        for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
            tmpOutput.append(SPACE);
        }

        //passo allo scudo RIGHT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(SPACE + YELLOW + SLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    tmpOutput.append(SPACE + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    tmpOutput.append(PURPLE + EQUAL + RESET + YELLOW + "O" + RESET);
                }
                break;
            case SINGLE_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the sixth line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the sixth line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine6(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        PrintVisitor printVisitor = new PrintVisitor();
        ArrayList<String> finalAttributes = new ArrayList<>();
        int currentLineLength;
        int totalSpace;
        int length = 21;
        Side east = component.getEast();
        Side west = component.getWest();

        component.accept(printVisitor);
        finalAttributes = printVisitor.getAttributes();

        //passo a costruire la sesta riga
        tmpOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(YELLOW + SLASH + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    tmpOutput.append(YELLOW + "O" + RESET + PURPLE + EQUAL + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //passo allo scudo LEFT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        if (finalAttributes.size() == 1) {
            for (int i = 3; i < length - 3; i++) {
                tmpOutput.append(SPACE);
            }
        } else {
            currentLineLength = getStringLengthWithoutANSI(finalAttributes.getLast());
            totalSpace = (length - 6) - currentLineLength;

            for (int i = 0; i < totalSpace / 2; i++) {
                tmpOutput.append(SPACE);
            }

            tmpOutput.append(finalAttributes.getLast());

            for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
                tmpOutput.append(SPACE);
            }
        }

        //passo allo scudo RIGHT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    tmpOutput.append(PURPLE + EQUAL + RESET + YELLOW + "O" + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the seventh line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the seventh line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine7(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;
        Side east = component.getEast();
        Side west = component.getWest();
        Side south = component.getSouth();

        //passo a costruire la settima riga
        tmpOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(YELLOW + SLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //passo allo scudo LEFT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //disegno il resto della settima riga, che varia in base a quale sia il Side south
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.BOTTOM)) {
            tmpOutput.append(SPACE);
            for (int i = 4; i < length - 4; i++) {
                tmpOutput.append(GREEN + UNDERLINE + RESET);
            }
            tmpOutput.append(SPACE);
        } else {
            switch (south.getType()) {
                case CANNON_HEAD:
                    if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }

                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);
                        tmpOutput.append(SPACE);
                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }

                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);
                        tmpOutput.append(SPACE);
                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }
                    } else {
                        if (component.getLoadType() != LoadType.CANNON) {
                            throw new RuntimeException("Cannon component expected");
                        }

                        for (int i = 0; i < 6; i++) {
                            tmpOutput.append(SPACE);
                        }

                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);
                        tmpOutput.append(SPACE);
                        tmpOutput.append(PURPLE + VERTICAL_LINE + RESET);

                        for (int i = 0; i < 6; i++) {
                            tmpOutput.append(SPACE);
                        }
                    }
                    break;
                case ENGINE_BACK:
                    if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(YELLOW + UNDERLINE + RESET);
                        }

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(YELLOW + UNDERLINE + RESET);
                        }

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(SPACE);
                        }
                    } else {
                        if (component.getLoadType() != LoadType.ENGINE) {
                            throw new RuntimeException("Engine component expected");
                        }

                        for (int i = 0; i < 6; i++) {
                            tmpOutput.append(SPACE);
                        }

                        for (int i = 0; i < 3; i++) {
                            tmpOutput.append(YELLOW + UNDERLINE + RESET);
                        }

                        for (int i = 0; i < 6; i++) {
                            tmpOutput.append(SPACE);
                        }
                    }
                    break;
                default:
                    for (int i = 3; i < length - 3; i++) {
                        tmpOutput.append(SPACE);
                    }
                    break;
            }
        }

        //passo allo scudo RIGHT
        if (component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(EQUAL + EQUAL);
                break;
            default:
                tmpOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Creates a visual representation (in text form) of the eighth line of a specific {@link ShipComponent}.
     *
     * @param component the <code>ShipComponent</code> that needs to be represented
     * @return a singular String, representing the eighth line of a specific <code>ShipComponent</code>
     * @author Daniele Panza
     */
    private String printLine8(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;
        Side south = component.getSouth();

        //passo a costruire l'ultima riga
        tmpOutput.append(VERTICAL_LINE);
        for (int i = 0; i < 4; i++) {
            tmpOutput.append(UNDERLINE);
        }

        //costruisco la parte centrale, che si basa sul Side south
        switch (south.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).isDouble()) {
                    tmpOutput.append(UNDERLINE);

                    tmpOutput.append(YELLOW + SLASH);
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                    tmpOutput.append(BACKSLASH + RESET);

                    tmpOutput.append(UNDERLINE);

                    tmpOutput.append(YELLOW + SLASH);
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                    tmpOutput.append(BACKSLASH + RESET);

                    tmpOutput.append(UNDERLINE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }

                    for (int i = 0; i < 4; i++) {
                        tmpOutput.append(UNDERLINE);
                    }

                    tmpOutput.append(YELLOW + SLASH);
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                    tmpOutput.append(BACKSLASH + RESET);

                    for (int i = 0; i < 4; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).isDouble()) {
                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }

                    tmpOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 5; i++) {
                        tmpOutput.append(UNDERLINE);
                    }

                    tmpOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 3; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }

                    for (int i = 0; i < 6; i++) {
                        tmpOutput.append(UNDERLINE);
                    }

                    tmpOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 6; i++) {
                        tmpOutput.append(UNDERLINE);
                    }
                }
                break;
            case SINGLE_CONNECTOR:
                for (int i = 0; i < 5; i++) {
                    tmpOutput.append(UNDERLINE);
                }

                tmpOutput.append(VERTICAL_LINE);
                tmpOutput.append(UNDERLINE);
                tmpOutput.append(VERTICAL_LINE);

                for (int i = 0; i < 5; i++) {
                    tmpOutput.append(UNDERLINE);
                }
                break;
            case DOUBLE_CONNECTOR:
                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 9; i++) {
                    tmpOutput.append(UNDERLINE);
                }

                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);
                break;
            case UNIVERSAL_CONNECTOR:
                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(UNDERLINE);
                }

                tmpOutput.append(VERTICAL_LINE);
                tmpOutput.append(UNDERLINE);
                tmpOutput.append(VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    tmpOutput.append(UNDERLINE);
                }

                tmpOutput.append(VERTICAL_LINE + VERTICAL_LINE);
                break;
            default:
                for (int i = 4; i < length - 4; i++) {
                    tmpOutput.append(UNDERLINE);
                }
                break;
        }

        //aggiungo il bordo destro
        for (int i = 0; i < 4; i++) {
            tmpOutput.append(UNDERLINE);
        }
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    /**
     * Transforms a singular String in an <code>ArrayList</code> of String, using the newline character as the divisor to decide how to split the initial String.
     *
     * @param stringToBeChanged the String to be transformed
     * @return an <code>ArrayList</code> of String, containing the same info as the argument <code>stringToBeChanged</code>
     * @author Daniele Panza
     */
    private ArrayList<String> transformStringToArray(String stringToBeChanged) {
        return new ArrayList<>(Arrays.asList(stringToBeChanged.split("\n")));
    }

    /**
     * Calculates and returns the length of the provided string, without counting any ANSI color codes.
     *
     * @param str the string to be evaluated, which may contain ANSI escape codes
     * @return the length of the inputted String, without any ANSI escape codes
     * @author Daniele Panza
     */
    private int getStringLengthWithoutANSI(String str) {
        return str.replaceAll("(\\x9B|\\x1B\\[)[0-?]*[ -\\/]*[@-~]", "").length();
    }

    /**
     * Calculates and returns the length (in characters) of the provided <code>int</code>.
     *
     * @param num the <code>int</code> whose length needs to be calculated
     * @return the length of the inputted <code>int</code>
     * @author Daniele Panza
     */
    private int getIntLength(int num) {
        String numStr = String.valueOf(num);
        return numStr.length();
    }

    /**
     * Determines the length of the longest <code>String</code>> in the provided <code>ArrayList</code> of <code>String</code>s.
     *
     * @param lines the <code>ArrayList</code> of <code>String</code>s to be evaluated
     * @return the length of the longest <code>String</code> in the <code>lines</code> argument
     * @author Alessandro Palliccia
     * @author Daniele Panza
     */
    private int findLongestLine(ArrayList<String> lines) {
        int longestLine = 0;
        for (String line : lines) {
            if (getStringLengthWithoutANSI(line) > longestLine) {
                longestLine = getStringLengthWithoutANSI(line);
            }
        }
        return longestLine;
    }

    /**
     * Determines the length of the longest <code>ArrayList</code>> in the provided <code>ArrayList</code> of <code>ArrayList</code>s of <code>String</code>s.
     *
     * @param lines the <code>ArrayList</code>  of <code>ArrayList</code>s of <code>String</code>s to be evaluated
     * @return the length of the longest <code>ArrayList</code> in the <code>lines</code> argument
     * @author Alessandro Palliccia
     * @author Daniele Panza
     */
    private int findLongestArrayLength(ArrayList<ArrayList<String>> lines) {
        int longestLine = 0;
        for (ArrayList<String> line : lines) {
            if (line.size() > longestLine) {
                longestLine = line.size();
            }
        }
        return longestLine;
    }

    /**
     * Determines whether the specific {@link Player} is currently active in the {@link it.polimi.ingsw.model.Game.Game}.
     *
     * @param playerName the nickname of the <code>Player</code> that needs to be checked
     * @return a <code>boolean</code> that answers the question "is this player active?"
     * @author Daniele Panza
     */
    private boolean isPlayerActive(String playerName) {
        try {
            ArrayList<Player> activePlayers = LocalModel.getInstance().getGame().getActivePlayerList();

            for (Player player : activePlayers) {
                if (player.getNickname().equals(playerName)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in checking playerStatus");
        }
    }

    /**
     * Looks for the specified {@link Player}'s credits, and returns them.
     * If the <code>attributes</code> argument is empty or null, it returns the credits of the <code>Player</code> who called this method.
     *
     * @param playerName the nickname of the <code>Player</code> whose credits need to be returned
     * @return the <code>Player</code>'s credits, as an <code>int</code>
     * @author Daniele Panza
     */
    private int getPlayerCredits(String playerName) {
        try {
            ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
            players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());

            if (playerName == null || playerName.isEmpty()) {
                playerName = TUIClientController.getInstance().getNickname();
            }

            for (Player player : players) {
                if (player.getNickname().equals(playerName)) {
                    return player.getCredits();
                }
            }
            throw new RuntimeException("Player not found when looking for player's credits");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in checking player's credits");
        }
    }

    /**
     * Looks for the specified {@link Player}'s ship's engine power, and returns it.
     * If the <code>attributes</code> argument is empty or null, it returns the credits of the <code>Player</code> who called this method.
     *
     * @param playerName the nickname of the <code>Player</code> whose engine power needs to be returned
     * @return the <code>Player</code>'s ship's engine power, as a <code>double</code>
     * @author Daniele Panza
     */
    private double getPlayerEnginePower(String playerName) {
        try {
            ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
            players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());

            if (playerName == null || playerName.isEmpty()) {
                playerName = TUIClientController.getInstance().getNickname();
            }

            for (Player player : players) {
                if (player.getNickname().equals(playerName)) {
                    return player.getShip().getShipGrid().getEnginePower();
                }
            }
            throw new RuntimeException("Player not found when looking for player's ship's engine power");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in checking player's ship's engine power");
        }
    }


    /**
     * Looks for the specified {@link Player}'s ship's firepower, and returns it.
     * If the <code>attributes</code> argument is empty or null, it returns the credits of the <code>Player</code> who called this method.
     *
     * @param playerName the nickname of the <code>Player</code> whose firepower needs to be returned
     * @return the <code>Player</code>'s ship's firepower, as a <code>double</code>
     * @author Daniele Panza
     */
    private double getPlayerFirePower(String playerName) {
        try {
            ArrayList<Player> players = LocalModel.getInstance().getGame().getActivePlayerList();
            players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());

            if (playerName == null || playerName.isEmpty()) {
                playerName = TUIClientController.getInstance().getNickname();
            }

            for (Player player : players) {
                if (player.getNickname().equals(playerName)) {
                    return player.getShip().getShipGrid().getFirePower();
                }
            }
            throw new RuntimeException("Player not found when looking for player's ship's firepower");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error in checking player's ship's fire power");
        }
    }
}
