package it.polimi.ingsw.view.tui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CombatZoneCard;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.Parser;
import it.polimi.ingsw.view.*;
import it.polimi.ingsw.model.Player.Player;

import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;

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
    private final String UNDERLINE = "_";
    private final String SLASH = "/";
    private final String BACKSLASH = "\\";
    private final String VERTICAL_LINE = "|";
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
     * Executes a drawing command based on the provided input string. The input command string
     * is parsed to identify the command name and its associated attributes. The appropriate draw
     * command is then executed with the parsed attributes, and the resulting output is sent
     * to the player's view.
     * @param command the input string representing the drawing command to be executed. The string
     *                includes a command name as its first token followed by the attributes.
     */
    @Override
    public void executeDrawCommand(String command) {

        //The control about the presence of the first token is done by the caller
        CommandName commandName = CommandName.valueOf(new Scanner(command).next());
        DrawCommand drawCommand = drawCommands.get(commandName);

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
        updatePlayerView(string);
    }

    @Override
    public void printPrompt(String prompt, CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName playerStateName) {
        updatePlayerView(prompt);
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
     * @param localCommandRegistry the local command registry containing commands specific to the local context
     * @param remoteCommandRegistry the remote command registry containing commands accessible through remote interactions
     * @param playerStateName the current player state name used to provide context in the help message
     * @return a formatted string representing the help message with command details
     */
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



    String printShip(String attributes) {
        //devo capire se questo metodo prende in input il nome del giocatore di cui si vuole mostrare la nave o se prende direttamente la nave

        /*
        faccio la griglia della nave in base al tipo di partita che stiamo facendo.
        Mi baso sulla dimensione della griglia nel codice, e poi le coordinate "errate" le colorerò di rosso (o magari metto dentro una X rossa)

        Occorre avere una dimensione standard per i quadrati, per cui la loro larghezza non vari in base al tipo di componente.

        */
        return "per evitare errori";
    }

    String printFlightBoard(String attributes) {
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

    String printHand(String attributes) {
        //devo capire come fa a capire quale mano mostrare (il giocatore chiamante può vedere solo la propria mano?)
    return "per evitare errori";
    }

    //nota: public è temporaneo, per fare testing
    public String printCurrentCard(String attributes) {
        PrintVisitor printVisitor = new PrintVisitor();
        int maxLineLenght = 0;
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> finalAttributes;
        int currentLineLength;
        int totalSpace;

       // Card cardToBePrinted = viewModel.getGame().getGameContextBean().getCurrentCard();

        //NOTA: INIZIO ZONA TEMPORANEA PER TESTING, AL SUO POSTO VA LA RIGA QUA SOPRA
        ArrayList<Card> tmp = new ArrayList<>();
        String stdPath = "src/main/java/it.polimi.ingsw/view/tui";
        ObjectMapper mapper = new ObjectMapper();
        try (
                FileReader reader = new FileReader(stdPath + "");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ) {
            tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
            }));
        } catch (Exception e) {
            return "error";
        }
        Card cardToBePrinted = tmp.getFirst();
        //FINE ZONA TEMPORANEA

        cardToBePrinted.accept(printVisitor);

        finalAttributes = printVisitor.getAttributes();
        //calcolo la larghezza massima della carta
        for(String line : finalAttributes) {
            if(line.length() > maxLineLenght) {
                maxLineLenght = line.length();
            }
        }
        maxLineLenght = maxLineLenght + 4;

        //creo le righe una per volta, e le inserisco in fila dentro lo StringBuilder
        finalOutput.append(SPACE);
        for(int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(SPACE).append(NEWLINE);

        finalOutput.append(SLASH);
        for(int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(BACKSLASH).append(NEWLINE);

        finalOutput.append(VERTICAL_LINE);
        currentLineLength = finalAttributes.getFirst().length();
        totalSpace = maxLineLenght - currentLineLength;
        for(int i = 0; i < totalSpace/2; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(finalAttributes.getFirst());
        for(int i = 0; i < totalSpace-(totalSpace/2); i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(VERTICAL_LINE);
        finalOutput.append(NEWLINE);

        finalOutput.append(VERTICAL_LINE);
        for(int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(VERTICAL_LINE);
        finalOutput.append(NEWLINE);

        for(int i = 1; i < finalAttributes.size(); i++) {
            String currentLine = finalAttributes.get(i);
            currentLineLength = currentLine.length();
            totalSpace = maxLineLenght - currentLineLength;
            finalOutput.append(VERTICAL_LINE);

            for(int j = 0; j < totalSpace/2; j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(finalAttributes.get(i));

            for(int j = 0; j < totalSpace-(totalSpace/2); j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(VERTICAL_LINE);
            finalOutput.append(NEWLINE);
        }

        finalOutput.append(BACKSLASH);
        for(int i = 0; i < maxLineLenght; i++) {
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
        //inoltre, non riesco a capire come centrare le scritte
        //(anche qui discorso analogo, posso centrarle se tengo come riferimento un tipo specifico di carta, ma non un solo codice per tutte)
    }

    //va deciso quale convenzione usare per scrivere il nome del giocatore dentro attributes
    String printHandCard(String attributes) {
        /*ArrayList<ArrayList<String>> multipleFinalAttributes = new ArrayList<>();
        ArrayList<Integer> maxLineLenghts = new ArrayList<>();
        ArrayList<Integer> maxCardContentHeight = new ArrayList<>();
        StringBuilder finalOutput = new StringBuilder();
        int currentLineLength;
        int totalSpace;

        //salvo il contenuto delle carte, già formattato, dentro un'opportuna struttura dati
        ArrayList<Player> playerList = viewModel.getGame().getActivePlayerList();
        for(int i = 0; i < playerList.size(); i++) {
            //NOTA: NON SONO SICURO SIA IL MODO GIUSTO DI LEGGERE "attributes"
            if(playerList.get(i).getNickname() == attributes) {
                //NOTA: VA SISTEMATO IL CASO IN CUI OPTIONAL VUOTO
                for(Card currentCard : playerList.get(i).getPlayerHand().getWatchedSmallDeck().get().getCards()) {
                    PrintVisitor currentPrintVisitor = new PrintVisitor();
                    currentCard.accept(currentPrintVisitor);
                    ArrayList<String> finalAttributes = currentPrintVisitor.getAttributes();
                    multipleFinalAttributes.add(finalAttributes);
                }
            }

            if(i == playerList.size()-1 && playerList.get(i).getNickname() != attributes) {
                return "Player not found";
            }
        }

        //calcolo la larghezza massima delle carte
        for(ArrayList<String> finalAttributes : multipleFinalAttributes) {
            maxLineLenghts.add(0);
            for(String line : finalAttributes) {
                if(line.length() > maxLineLenghts.getLast()) {
                    maxLineLenghts.set(maxLineLenghts.size()-1, line.length()+4);
                }
            }
        }

        //creo le righe una per volta, e le inserisco in fila dentro lo StringBuilder
        for(int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(SPACE);
            for(int j = 0; j < maxLineLenghts.get(i); j++) {
                finalOutput.append(UNDERLINE);
            }
            finalOutput.append(SPACE).append(SPACE + SPACE);
        }
        finalOutput.append(NEWLINE);


        for(int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(SLASH);
            for(int j = 0; j < maxLineLenghts.get(i); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(BACKSLASH).append(SPACE + SPACE);
        }
        finalOutput.append(NEWLINE);

        for(int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(VERTICAL_LINE);
            currentLineLength = multipleFinalAttributes.get(i).getFirst().length();
            totalSpace = maxLineLenghts.get(i) - currentLineLength;
            for(int j = 0; j < totalSpace/2; j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(multipleFinalAttributes.get(i).getFirst());
            for(int j = 0; j < totalSpace-(totalSpace/2); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(VERTICAL_LINE).append(SPACE+SPACE);
        }
        finalOutput.append(NEWLINE);

        for(int i = 0; i < multipleFinalAttributes.size(); i++) {
            finalOutput.append(VERTICAL_LINE);
            for(int j = 0; j < maxLineLenghts.get(i); j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(VERTICAL_LINE).append(SPACE+SPACE);
        }
        finalOutput.append(NEWLINE);

         */

/*da qua in avanti non ho ancora deciso come fare.
  Potrei calcolare l'altezza delle varie carte, fare un metodo che stampa tutte le righe correttamente fino a che
  si arriva alla stessa altezza della prima carta (più specificatamente, dei contenuti della prima carta. Manca ancora l'ultima riga).
  Intanto, faccio un controllo sulle altre carte, e quando si raggiunge la loro altezza (faccio un if), allora per loro stampo la riga
  finale \_____/.
  Una volta finito questo grosso ciclo, stampo la riga finale per la prima carta, e poi rimane da gestire il caso in cui le altre carte
  non siano ancora finite o siano alte uguali.
  Potrei usare un if anche qua


*/

        /*
        //calcolo l'altezza interna massima delle carte (con altezza interna prendo come riferimento il numero di righe di contenuto
        for(int i = 0; i < multipleFinalAttributes.size(); i++) {
            maxCardContentHeight.add(multipleFinalAttributes.get(i).size()-1);
        }

        for(int i = 1; i < maxCardContentHeight.get(1); i++) {
            for(int j = 0; j < multipleFinalAttributes.size(); j++) {
                //if(i == maxCardContentHeight.get(j)) {
                // }
                //forse devo fare tre casi: if( i <) allora il codice sotto
                //if( i == ) allora sono di 1 sotto l'ultima riga, e devo disegnare \____/
                //if (i > ) allora metto degli SPACE

                finalOutput.append(VERTICAL_LINE);
                currentLineLength = multipleFinalAttributes.get(j).get(i).length();
                totalSpace = maxLineLenghts.get(j) - currentLineLength;
                for(int k = 0; k < totalSpace/2; k++) {
                    finalOutput.append(SPACE);
                }
                finalOutput.append(multipleFinalAttributes.get(j).get(i));
                for(int k = 0; k < totalSpace-(totalSpace/2); k++) {
                    finalOutput.append(SPACE);
                }
                finalOutput.append(VERTICAL_LINE).append(SPACE+SPACE);
            }
            finalOutput.append(NEWLINE);
        }

        for(int i = 1; i < finalAttributes.size(); i++) {
            String currentLine = finalAttributes.get(i);
            currentLineLength = currentLine.length();
            totalSpace = maxLineLenght - currentLineLength;
            finalOutput.append(VERTICAL_LINE);

            for(int j = 0; j < totalSpace/2; j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(finalAttributes.get(i));

            for(int j = 0; j < totalSpace-(totalSpace/2); j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(VERTICAL_LINE);
            finalOutput.append(NEWLINE);
        }


        finalOutput.append(BACKSLASH);
        for(int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(SLASH).append(NEWLINE);

        return finalOutput.toString();

         */
        return "per evitare errori";
    }

    String printComponent(String attributes) {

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

         ______________________________
        |                              |
        |                              |
        |                              |
        |                              |
        |  Purple Life Support System  |
        |              E               |
        |                              |
        |                              |
        |                              |
        |______________________________|

         */


        return "per evitare errori";
    }

}
