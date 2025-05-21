package it.polimi.ingsw.view.tui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CombatZoneCard;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Deck.Deck;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.Parser;
import it.polimi.ingsw.view.*;
import it.polimi.ingsw.model.Player.Player;

import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.reflect.Array;
import java.util.*;

/**
 * This class manages the visual rendering and command execution for a game,
 * specifically adapting the output to a textual format intended for players interacting via a terminal.
 */
public class DrawTUI implements Draw {

    private final PlayerView playerView;
    private final ViewModel viewModel;

    //ANSI colors area
    private final String NEWLINE = "\n";
    private final String SPACE = " ";
    private final String UNDERLINE = "_";
    private final String SLASH = "/";
    private final String BACKSLASH = "\\";
    private final String VERTICAL_LINE = "|";
    private final String TAB = "\t";
    private final String RED = "\u001B[31m";
    private final String GREEN = "\u001B[32m";
    private final String YELLOW = "\u001B[33m";
    private final String BLUE = "\u001B[34m";
    private final String PURPLE = "\u001B[35m";
    private final String CYAN = "\u001B[36m";
    private final String WHITE = "\u001B[37m";
    private final String RESET = "\u001B[0m";
    private final String YELLOW_CRATE = "\uD83D\uDFE8";
    private final String BLUE_CRATE = "\uD83D\uDFE6";
    private final String RED_CRATE = "\uD83D\uDFE5";
    private final String GREEN_CRATE = "\uD83D\uDFE9";
    private final String PLANET1 = "\uD83E\uDE90";
    private final String PLANET2 = "\uD83C\uDF15";
    private final String PLANET3 = "\uD83C\uDF11";
    private final String PLANET4 = "\uD83C\uDF0F";
    private final String SMALL_FIRE = "\uD83E\uDE78";
    private final String BIG_FIRE = "\uD83D\uDD25";
    private final String SMALL_METEOR = "\u2604";
    private final String BIG_METEOR = "\uD83D\uDD25";
    private final String ALIEN = "\uD83D\uDC7D";
    private final String HUMAN = "\uD83E\uDDD1";
    private final String BATTERY = "\uD83D\uDD0B";
    private final String PURPLE_CIRCLE = "\uD83D\uDFE3";
    private final String BROWN_CIRCLE = "\uD83D\uDFE4";
    private final String ROCKET = "\uD83D\uDE80";
    private final String CROSS_MARK = "\u274C";

    private final String RED_BACKGROUND = "\u001B[41m";
    private final String GREEN_BACKGROUND = "\u001B[42m";
    private final String YELLOW_BACKGROUND = "\u001B[43m";
    private final String BLUE_BACKGROUND = "\u001B[44m";


    /*
    Map<LightPlayerStateName, Map<DrawCommandName, DrawCommand>>
     */
    private HashMap<CommandName, DrawCommand> drawCommands;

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

        //Create command mappings
        new DrawTUICommandMapper(drawCommands, stateDefaultDrawCommands, this).start();
    }

    /**
     * Displays the provided error message by merging it with the player state's action prompt
     * if available, and then sends the output to the player view.
     *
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
     * @param playerStateName the name of the current light player state
     */
    @Override
    public void renderCurrentState(PlayerStateName playerStateName) {
        if (stateDefaultDrawCommands.containsKey(playerStateName)) {
            DrawCommand defaultCommand = stateDefaultDrawCommands.get(playerStateName);
            String renderedView = defaultCommand.execute(null);
            updatePlayerView(renderedView);
        }
    }

    /**
     * Executes a drawing command based on the provided input string. The input command string
     * is parsed to identify the command name and its associated attributes. The appropriate draw
     * command is then executed with the parsed attributes, and the resulting output is sent
     * to the player's view.
     *
     * @param command the input string representing the drawing command to be executed. The string
     *                includes a command name as its first token followed by the attributes.
     */
    @Override
    public void executeDrawCommand(String command) {

        //The control about the presence of the first token is done by the caller
        CommandName commandName = CommandName.valueOf(new Scanner(command).next().toUpperCase(Locale.US));
        DrawCommand drawCommand = drawCommands.get(commandName);

        //Removes first token(the command name).
        String attributes = Parser.removeFirstToken(command);

        //Calls the correct command only with a list of attributes, that list needs to be parsed.
        String result = drawCommand.execute(attributes);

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
        if (playerStateName != null) {
            String string = printHelpMessage(localCommandRegistry, remoteCommandRegistry, playerStateName);
            updatePlayerView(string);

            //The default drawing of the current state
            renderCurrentState(playerStateName);
        }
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

    @Override
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry,
                              CommandRegistry localCommandRegistry, StatusCode statusCode, Integer messageID) {

        //First: the message from the server
        printPrompt(prompt, statusCode);

        //Second: the help message
        showHelpMessage(localCommandRegistry, remoteCommandRegistry, playerStateName);


    }


    /**
     * Sends the output to the playerView
     */
    private void updatePlayerView(String output) {
        playerView.printOut(output);
    }


    /**
     * Generates and returns a formatted help message that includes information about
     * the current player state and available commands. The message is constructed
     * by combining commands from both local and remote command registries, if available.
     *
     * @param localCommandRegistry  the local command registry containing commands specific to the local context
     * @param remoteCommandRegistry the remote command registry containing commands accessible through remote interactions
     * @param playerStateName       the current player state name used to provide context in the help message
     * @return a formatted string representing the help message with command details
     */
    String printHelpMessage(CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName playerStateName) {
        StringBuilder builder = new StringBuilder();
        builder.append(YELLOW);
        builder.append("-".repeat(10)).append(NEWLINE);
        builder.append("Info : ").append(playerStateName.getAction()).append(NEWLINE);
        builder.append("Available commands:").append(NEWLINE);
        builder.append(">h : help").append(NEWLINE);
        builder.append(">conn : <nickname> : connect using your nickname").append(NEWLINE);
        builder.append(">dis : disconnect").append(NEWLINE);
        for(CommandDefinition command: localCommandRegistry.getCommands()){
            System.out.println(command.getName().toString());
        }
        if (localCommandRegistry != null) {
            ArrayList<CommandDefinition> commands = localCommandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(">").append(command.getName().toString().toLowerCase(Locale.ROOT)).append(":").append(SPACE)
                        .append(command.getHints()).append(":").append(command.getDescription()).append(NEWLINE);
            }
        }
        for(CommandDefinition command: remoteCommandRegistry.getCommands()){
            System.out.println(command.getName().toString());
        }
        System.out.println("ti giuro ho provato a stampare i remotecommandregistry");
        if (remoteCommandRegistry != null) {
            ArrayList<CommandDefinition> commands = remoteCommandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(">").append(command.getName().toString().toLowerCase(Locale.ROOT)).append(":").append(SPACE)
                        .append(command.getHints()).append(":").append(command.getDescription()).append(NEWLINE);
            }
        }
        builder.append("-".repeat(10));
        builder.append(RESET);
        return builder.toString();
    }

    private String drawErrorMessage(String string){
        return RED + string + RESET;
    }

    String printRemainingRockets(String attributes) {
        StringBuilder builder = new StringBuilder();
        ArrayList<RocketColor> rockets = viewModel.getGame().getGameContextBean().getRemainingRocketColor();
        if (!rockets.isEmpty()) {
            for (RocketColor rocketColor : rockets) {
                builder.append(drawRocket(rocketColor));
            }
        } else {
            builder.append(drawErrorMessage("No rockets left"));
        }
        return builder.toString();
    }

    private String drawRocket(RocketColor rocketColor) {
        StringBuilder builder = new StringBuilder();
        switch (rocketColor) {
            case RED -> builder.append(RED_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case BLUE -> builder.append(BLUE_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case GREEN -> builder.append(GREEN_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
            case YELLOW -> builder.append(YELLOW_BACKGROUND).append(ROCKET).append(RESET).append(TAB);
        }
        return builder.toString();
    }

    String printPlayers(String attributes) {
        if(viewModel.getGame()!=null) {
            ArrayList<Player> players = viewModel.getGame().getActivePlayerList();
            players.addAll(viewModel.getGame().getDefeatedPlayersList());
            StringBuilder builder = new StringBuilder();
            for (Player player : players) {
                builder.append(player.getNickname()).append(TAB);
                if (player.getRocketColor() != null) {
                    builder.append(drawRocket(player.getRocketColor()));
                    builder.append(NEWLINE);
                } else {
                    builder.append(CROSS_MARK);
                    builder.append(NEWLINE);
                }
            }
            return builder.toString();
        }
        else return drawErrorMessage("Can't execute this, game didn't start yet");
    }




    public String printShip(String attributes) {
        //devo capire se questo metodo prende in input il nome del giocatore di cui si vuole mostrare la nave o se prende direttamente la nave

        /*
        faccio la griglia della nave in base al tipo di partita che stiamo facendo.
        Mi baso sulla dimensione della griglia nel codice, e poi le coordinate "errate" le colorerò di rosso (o magari metto dentro una X rossa)

        Occorre avere una dimensione standard per i quadrati, per cui la loro larghezza non vari in base al tipo di componente.

        */
        return "per evitare errori";
    }

    public String printFlightBoard(String attributes) {
        //per come ho pensato questo metodo, in realtà stampa la flightroute. Stavo pensando di stampare le posizioni iniziali, se un giocatore si trova su di quelle
        FlightRoute flightroute = viewModel.getGame().getFlightRoute();

        /*

        La posizione effettiva dei giocatori va presa dalla classe player

        nomi: Player1, Player2, Player3, Player4

         ___________            ___________                         ___________                         ___________
        /           \          /           \                       /           \                       /           \
        |     0     |          |     1     |                       |     3     |                       |     6     |
        |  Player1  |   --->   |  Player2  |   --->   ...   --->   |  Player3  |   --->   ...   --->   |  Player4  |
        |           |          |           |                       |           |                       |           |
        \___________/          \___________/                       \___________/                       \___________/

        I numeri mostrati non sono le posizioni tipo "primo, secondo, ...", ma le distanze dal chiamante del comando.
        In questo esempio qua sopra è stato Player1 a chiamare il comando.

        Se uso questa strategia qua sopra, ho bisogno di un altro metodo per stampare le posizioni iniziali vuote.

        Altro tipo di disegno, e altro esempio (le posizioni iniziali):

        |\         |\         |\         |\         |\         |\         |\
        | \        | \        | \        | \        | \        | \        | \
        |  \       |  \       |  \       |  \       |  \       |  \       |  \
        | 4 | ---- | 3 | ---- |   | ---- | 2 | ---- |   | ---- |   | ---- | 1 |
        |  /       |  /       |  /       |  /       |  /       |  /       |  /
        | /        | /        | /        | /        | /        | /        | /
        |/         |/         |/         |/         |/         |/         |/
      Player1    Player2
        2°          1°
      1 position behind
      Distance: -1


         */

        return "per evitare errori";
    }

    public String printHand(String attributes) {
        try {
            String callerName = playerView.getNickname();
            ArrayList<Player> playerList = viewModel.getGame().getActivePlayerList();
            for (int i = 0; i < playerList.size(); i++) {
                if (playerList.get(i).getNickname().equals(callerName)) {
                    playerList.get(i).getPlayerHand().getCurrentTile().ifPresent(this::printComponent);
                    //NOTA PER ALESSANDRO: NON SONO RIUSCITO A FARE USO CORRETTO DI UN QUALCHE "else". OrElse che ho trovato dalla documentazione degli optional non ha lo stesso comportamento (in questa situazione) di un else normale (di un "ifNotPresent" per intenderci)

                    playerList.get(i).getPlayerHand().getWatchedSmallDeck().ifPresent(this::printHandCards);
                }

                //NON SONO SICURO SIA IL MODO GIUSTO DI LANCIARE UNA SORTA DI ERRORE.
                if (i == playerList.size() - 1 && playerList.get(i).getNickname() != attributes) {
                    return "Player not found";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        return "per evitare errori";
    }

    public String printCurrentCard(String attributes) {
        PrintVisitor printVisitor = new PrintVisitor();
        int maxLineLength = 0;
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> finalAttributes;
        int currentLineLength;
        int totalSpace;

        Card cardToBePrinted = viewModel.getGame().getGameContextBean().getCurrentCard();
        cardToBePrinted.accept(printVisitor);

        finalAttributes = printVisitor.getAttributes();

        //calcolo la larghezza massima della carta
        for (String line : finalAttributes) {
            if (line.length() > maxLineLength) {
                maxLineLength = line.length();
            }
        }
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
        currentLineLength = finalAttributes.getFirst().length();
        totalSpace = maxLineLength - currentLineLength;
        for (int i = 0; i < totalSpace / 2; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(finalAttributes.getFirst());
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

        for (int i = 1; i < finalAttributes.size(); i++) {
            String currentLine = finalAttributes.get(i);
            currentLineLength = currentLine.length();
            totalSpace = maxLineLength - currentLineLength;
            finalOutput.append(VERTICAL_LINE);

            for (int j = 0; j < totalSpace / 2; j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(finalAttributes.get(i));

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

    //va deciso quale convenzione usare per scrivere il nome del giocatore dentro attributes
    private String printHandCards(Deck deckToBePrinted) {
        ArrayList<ArrayList<String>> multipleFinalAttributes = new ArrayList<>();
        ArrayList<Integer> maxLineLengths = new ArrayList<>();
        ArrayList<Integer> maxCardContentHeight = new ArrayList<>();
        StringBuilder finalOutput = new StringBuilder();
        int currentLineLength;
        int totalSpace;
        int maxHeightIndex = 0;

        //salvo il contenuto delle carte, già formattato, dentro un'opportuna struttura dati
        for (Card currentCard : deckToBePrinted.getCards()) {
            PrintVisitor currentPrintVisitor = new PrintVisitor();
            currentCard.accept(currentPrintVisitor);
            ArrayList<String> finalAttributes = currentPrintVisitor.getAttributes();
            multipleFinalAttributes.add(finalAttributes);
        }

        //calcolo la larghezza massima delle carte
        for (ArrayList<String> finalAttributes : multipleFinalAttributes) {
            maxLineLengths.add(0);
            for (String line : finalAttributes) {
                if (line.length() > maxLineLengths.getLast()) {
                    maxLineLengths.set(maxLineLengths.size() - 1, line.length() + 4);
                }
            }
        }

        //creo le righe una per volta, e le inserisco in fila dentro lo StringBuilder
        for (int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(SPACE);
            for (int j = 0; j < maxLineLengths.get(i); j++) {
                finalOutput.append(UNDERLINE);
            }
            finalOutput.append(SPACE).append(SPACE + SPACE);
        }
        finalOutput.append(NEWLINE);


        for (int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(SLASH);
            for (int j = 0; j < maxLineLengths.get(i); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(BACKSLASH).append(SPACE + SPACE);
        }
        finalOutput.append(NEWLINE);

        for (int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(VERTICAL_LINE);
            currentLineLength = multipleFinalAttributes.get(i).getFirst().length();
            totalSpace = maxLineLengths.get(i) - currentLineLength;
            for (int j = 0; j < totalSpace / 2; j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(multipleFinalAttributes.get(i).getFirst());
            for (int j = 0; j < totalSpace - (totalSpace / 2); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(VERTICAL_LINE).append(SPACE + SPACE);
        }
        finalOutput.append(NEWLINE);

        for (int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(VERTICAL_LINE);
            for (int j = 0; j < maxLineLengths.get(i); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(VERTICAL_LINE).append(SPACE + SPACE);
        }
        finalOutput.append(NEWLINE);

        //calcolo l'altezza interna massima delle carte (con altezza interna prendo come riferimento il numero di righe di contenuto)
        for (int i = 0; i < multipleFinalAttributes.size(); i++) {
            maxCardContentHeight.add(multipleFinalAttributes.get(i).size());
        }

        //calcolo l'indice della carta con più righe di contenuto
        for (int i = 0; i < multipleFinalAttributes.size(); i++) {
            if (maxCardContentHeight.get(i) > maxCardContentHeight.get(maxHeightIndex)) {
                maxHeightIndex = i;
            }
        }

        //stampo tante righe quante sono quelle (di contenuto) della carta con più contenuto
        for (int i = 1; i <= maxCardContentHeight.get(maxHeightIndex); i++) {
            for (int j = 0; j < multipleFinalAttributes.size(); j++) {
                if (i < maxCardContentHeight.get(j)) {
                    finalOutput.append(VERTICAL_LINE);
                    currentLineLength = multipleFinalAttributes.get(j).get(i).length();
                    totalSpace = maxLineLengths.get(j) - currentLineLength;
                    for (int k = 0; k < totalSpace / 2; k++) {
                        finalOutput.append(SPACE);
                    }
                    finalOutput.append(multipleFinalAttributes.get(j).get(i));
                    for (int k = 0; k < totalSpace - (totalSpace / 2); k++) {
                        finalOutput.append(SPACE);
                    }
                    finalOutput.append(VERTICAL_LINE).append(SPACE + SPACE);
                } else if (i == maxCardContentHeight.get(j)) {
                    finalOutput.append(BACKSLASH);
                    for (int k = 0; k < maxLineLengths.get(j); k++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(SLASH).append(SPACE + SPACE);
                } else if (i > maxCardContentHeight.get(j)) {
                    finalOutput.append(SPACE);
                    for (int k = 0; k < maxLineLengths.get(j); k++) {
                        finalOutput.append(SPACE);
                    }
                    finalOutput.append(SPACE).append(SPACE + SPACE);
                }
            }
            finalOutput.append(NEWLINE);
        }
        return finalOutput.toString();
    }

    //potrei fare questo metodo che prende in input un componente direttamente, e farlo come metodo privato chiamato da printHand o printShip
    private String printComponent(ShipComponent component) {
        int length = 36;
        int height = 13;        //PROBABIMENTE INUTILE
        StringBuilder finalOutput = new StringBuilder();
        StringBuilder currentLine = new StringBuilder();
        ArrayList<String> finalAttributes = new ArrayList<>();
        int currentLineLength;
        int totalSpace;

        switch (component.getLoadType()) {
            case HUMAN:
                finalAttributes.add("Cabin");
                Cabin cabin = (Cabin) component;
                if (!cabin.isEmpty()) {
                    if (cabin.getNumOfHumans() != 0) {
                        for (int i = 0; i < cabin.getNumOfHumans(); i++) {
                            currentLine.append(HUMAN);
                        }
                        finalAttributes.add(currentLine.toString());
                        currentLine.setLength(0);
                    } else {
                        Alien alien = (Alien) cabin.getCrewMembers().getFirst();
                        switch (alien.getColor()) {
                            case PURPLE:
                                finalAttributes.add(ALIEN + PURPLE_CIRCLE);
                                break;
                            case BROWN:
                                finalAttributes.add(ALIEN + BROWN_CIRCLE);
                                break;
                        }
                    }
                }
            case ENGINE:

                finalAttributes.add("Engine");
        }

        /*
        I riquadri vanno fatti grandi uguali di dimensione, in modo che siano compatibili con la griglia della ship poi.

        Ogni nome viene scritto in un colore diverso.

        I tipi sono:                                    colore:

        Brown Life Support System                       Marrone
        Purple Life Support System                      Viola
        Battery Component                               Verde chiaro
        Cabin                                           Bianco
        Engine                                          Giallo
        Cannon                                          Rosa
        Double Engine                                   Giallo
        Double Cannon                                   Rosa
        Cargo Hold                                      Azzurro
        Special Cargo Hold                              Rosso
        Shield Generator                                Verde scuro
        Structural Module                               Bianco

        Posso provare ad integrare delle emoji per renderli più facilmente riconoscibili.
        Mentre per i connettori vorrei provare a fare text art


        Il nome più lungo ha 26 caratteri (purple life ...).
        Occorre poi almeno 2 di distanza dai bordi, e poi i 2 connettori, quindi vediamo:

        |                              |
        Spazio 30, mancano i connettori laterali.
        Per lato liscio, lascio comunque lo spazio, ma non disegno niente.

        esempi di come disegnare i vari connettori sui vari lati (non sono componenti effettivamente realizzabili)

         ____________________________________
        |    |          |    |          |    |
        |    \          /    \          /    |
        |     \________/      \________/     |
        |===                              ===|
        |                                    |
        |___                              ___|
        |            Double Engine           |
        |___                              ___|          //eventuali emote vanno al centro di questa riga
        |                                    |
        |===   ________        ________   ===|
        |     /        \      /        \     |
        |    /          \    /          \    |
        |____|__________|____|__________|____|

         ____________________________________
        |    |  |      |      |      |  |    |
        |    |  |      |      |      |  |    |
        |                                 ___|
        |                                /   |
        |                               |    |
        |                                \___|
        |           Double Engine         ___|
        |                                /   |          //eventuali emote vanno al centro di questa riga
        |                               |    |
        |                                \___|
        |                                    |
        |    |  |      |      |      |  |    |
        |____|__|______|______|______|__|____|


         ____________________________________
        |            |          |            |
        |            \          /            |
        |             \________/             |
        |                                ____|
        |                               /    |
        |                              /     |
        |               Engine        |      |
        |                              \     |          //eventuali emote vanno al centro di questa riga
        |                               \____|
        |              ________              |
        |             /        \             |
        |            /          \            |
        |____________|__________|____________|

         ____________________________________
        |                 ()                 |
        |                 ||                 |
        |                 ||                 |
        |                                    |
        |                                    |
        |                                    |
        |O===           Cannon           ===O|
        |                                    |          //eventuali emote vanno al centro di questa riga
        |                                    |
        |                                    |
        |                 ||                 |
        |                 ||                 |
        |_________________()_________________|

         ____________________________________
        |              ()    ()              |
        |              ||    ||              |
        |              ||    ||              |
        |                                    |
        |                                    |
        |O===                            ===O|
        |            Double Cannon           |
        |O===                            ===O|          //eventuali emote vanno al centro di questa riga
        |                                    |
        |                                    |
        |              ||    ||              |
        |              ||    ||              |
        |______________()____()______________|

         ____________________________________
        |    |  |      |      |      |  |    |
        |    |  |      |      |      |  |    |
        |                                    |
        |===                              ===|
        |                                    |
        |___                              ___|
        |     Purple Life Support System     |
        |___                              ___|          //eventuali emote vanno al centro di questa riga
        |                                    |
        |===                              ===|
        |                                    |
        |    |  |      |      |      |  |    |
        |____|__|______|______|______|__|____|

         ____________________________________
        |    |  |      |      |      |  |    |
        |    |  |      |      |      |  |    |
        |                                    |
        |===                              ===|
        |                                    |
        |___                              ___|
        |     Purple Life Support System     |
        |___                              ___|          //eventuali emote vanno al centro di questa riga
        |                                    |
        |===                              ===|
        |                                    |
        |    |  |      |      |      |  |    |
        |____|__|______|______|______|__|____|

        Le dimensioni finali sono larghezza interna 36 caratteri, altezza 13 righe


         */


        return "per evitare errori";
    }

}
