package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.utils.Parser;
import it.polimi.ingsw.view.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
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
     * Merges the provided visual content with the action prompt associated with the current player state.
     * If the player's state provides a valid action prompt, the visual content is augmented with newline
     * separators followed by the action prompt. Otherwise, the original visual content is returned unchanged.
     * @param visual the visual content to be merged with the player state's action prompt
     * @return a string representing the merged content if an action prompt exists, or the original visual content if no prompt is available
     */
    private String mergeStateActionWithVisual(String visual) {
        PlayerStateName playerStateName = playerView.getPlayerState();
        String prompt = playerStateName.getAction();
        if (prompt != null) {
            StringBuilder mergedContent = new StringBuilder(prompt);

            // Add a specified number of newline characters for separation
            mergedContent.append(NEWLINE.repeat(OUTPUT_TO_PROMPT_SPACE));

            // Append the prompt content after the newlines
            mergedContent.append(visual);

            // Return the final combined string
            return mergedContent.toString();
        } else {
            return visual;
        }
    }

    /**
     * Displays the provided error message by merging it with the player state's action prompt
     * if available, and then sends the output to the player view.
     * @param error the error message to be displayed
     */
    @Override
    public void showError(String error) {
        String errorRed = RED + error + RESET;
        //Merges the renderedView(concatenate with some carriage returns) with the prompt to be visualized.
        //String mergedString = mergeStateActionWithVisual(errorRed);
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

        //The default command depends only on the state of the player. Every default draw command is associated
        //with only one state(for this reason the map). A state cannot be associated with a default draw command,
        //that's not mandatory.
        if (stateDefaultDrawCommands.containsKey(lightPlayerStateName)) {
            DrawCommand defaultCommand = stateDefaultDrawCommands.get(lightPlayerStateName);

            //Note : every default command always accept null as attributes, it doesn't use it
            String renderedView = defaultCommand.execute(null);

            //String mergedVisualWithPrompt = mergeStateActionWithVisual(renderedView);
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
    public void showHelpMessage(CommandRegistry commandRegistry) {
        String string = printHelpMessage(commandRegistry);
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

    String printHelpMessage(CommandRegistry commandRegistry) {
        StringBuilder builder = new StringBuilder();
        builder.append(CYAN);
        builder.append("-".repeat(10)).append(NEWLINE);
        builder.append("Info : ").append(playerView.getPlayerState().getAction()).append(NEWLINE);
        builder.append("Available commands:").append(NEWLINE);
        builder.append("h : help").append(NEWLINE);
        builder.append("dis : disconnect").append(NEWLINE);
        if(commandRegistry!=null) {
            ArrayList<CommandDefinition> commands = commandRegistry.getCommands();
            for (CommandDefinition command : commands) {
                builder.append(command.getName()).append(":").append(SPACE).append(command.getHints()).append(NEWLINE);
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


         */

        return "per evitare errori";
    }

    String printHand(String attributes) {
        //devo capire come fa a capire quale mano mostrare (il giocatore chiamante può vedere solo la propria mano?)
    return "per evitare errori";
    }

    String printCurrentCard(String attributes) {
        //non ho ben capito come trovare la carta dalla String attributes. (sinceramente ho copiato dai comandi sopra, ma non usano questa stringa e negli use case loro non viene passata in input)
/*
        AttributeExtractorVisitor cardVisitor = viewModel.getAttributeExtractorVisitor();

        Optional<Card> cardToBePrinted = viewModel.getGame().getFlightBoard().getCurrentCard();
        cardToBePrinted.ifPresent(cardToBePrinted1 -> cardVisitor.visit(cardToBePrinted1));
//ELSE?

        ArrayList<String> linesList = new ArrayList<>();
        String cardName = cardVisitor.getName();

 */
        //come faccio visto che nel visitor non ci sono optional? faccio un if != null?

        //@outdated comment
        //prima creo la riga con il nome separatamente e capisco la larghezza della carta (potrei fare |, 4 spazi, nome, 4 spazi, |)
        //poi creo il resto?

        //non riesco a capire come formattare la larghezza in modo che il riquadro della carta sia uniforme.
        //So farlo se tengo come riferimento un tipo di carta, però poi un'altra carta ha bisogno di larghezze diverse,
        //e non mi posso basare sulla sola larghezza del nome (magari un attributo dopo è più largo).
        /*
        riferimento:

        Il senso è:
        nome carta
        giorni persi
        requisiti
        potenziali perdite
        potenziali vincite

         _______________________________
        /                               \
        |    STAZIONE ABBANDONATA       |
        |                               |
        |    Travel days lost: 1        |
        |    CrewMembers required: 5    |
        |    Available goods:           |
        |    (EMOJI)                    |
        \_______________________________/

         ___________________________
        /                           \
        |    SCHIAVISTI    |
        |                  |
        |   Travel days lost: 1     |
        |   Cannon strength required: 6 |
        |   Gainable credits: 5     |
        \___________________________/


        Il trucco dovrebbe essere il seguente:

        Scrivo il contenuto delle stringhe che devo stampare
        Trovo quella più lunga.
        A lei aggiungo |, 1 spazio, la stringa, 1 spazio, |
        Conto il numero di caratteri di questa stringa costruita.
        Uso questa info per creare le altre righe (in base alle regole che avevo scritto e che sono andate cancellate)

        Potrei semplicemente trovare la riga più lunga, tramite un ciclo for?


        Adesso provo a scrivere tutte le possibili righe, tramite l'uso di esempi di output

        (Lettera singola sta al posto di una emoji)
         _________________________
        /                         \
        |    ABANDONED STATION    |
        |                         |
        | Losable travel days: 1  |
        | Crewmembers required: 5 |
        |  Available goods: C C   |
        \_________________________/

         _____________________________
        /                             \
        |           SLAVERS           |
        |                             |
        |   Losable travel days: 1    |
        | Cannon strength required: 6 |
        |   Losable crewmembers: 3    |
        |     Earnable credits: 5     |
        \_____________________________/

         ________________________
        /                        \
        |        PLANETS         |
        |                        |
        | Losable travel days: 3 |
        |      P: C C C C C      |
        |        P: C C C        |
        |       P: C C C C       |
        |         P: C C         |
        \________________________/

         _____________________________
        /                             \
        |          SMUGGLERS          |
        |                             |
        |   Losable travel days: 1    |
        | Cannon strength required: 8 |
        |      Losable goods: 3       |
        |   Available goods: C C C    |
        \_____________________________/

         _____________________________
        /                             \
        |           PIRATES           |
        |                             |
        |   Losable travel days: 1    |
        | Cannon strength required: 5 |
        |       Incoming shots:       |
        |         Top: F F F          |
        |     Earnable credits: 4     |
        \_____________________________/

         ________________________
        /                        \
        |     ABANDONED SHIP     |
        |                        |
        | Losable travel days: 1 |
        | Losable crewmembers: 4 |
        |  Earnable credits: 6   |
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

        return "per evitare errori";
    }

    String printSpecificCard(String attributes) {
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
