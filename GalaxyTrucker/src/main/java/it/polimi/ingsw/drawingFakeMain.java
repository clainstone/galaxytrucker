package it.polimi.ingsw;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.*;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class drawingFakeMain {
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

    /**
     * Turns a directory in a Set of Strings of the names of the files in such directory.
     * In doing so, it filters out the eventual other directory present inside the one being turned into a collection.
     *
     * @param dir the directory to be turned into a collection of the names of the files in it
     * @return the Set of Strings of the names of the files in the directory
     * @author Alessandro Palliccia
     */
    private Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(Objects.requireNonNull(new File(dir).listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }

    public String printCurrentCard(String attributes) {
        PrintVisitor printVisitor = new PrintVisitor();
        int maxLineLenght = 0;
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> finalAttributes;
        int currentLineLength;
        int totalSpace;

        // Card cardToBePrinted = viewModel.getGame().getGameContextBean().getCurrentCard();

        //Add the path to the index
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream indexReader = getClass().getClassLoader().getResourceAsStream("components/index.txt");
             BufferedReader indexBufferedReader = new BufferedReader(new InputStreamReader(indexReader));
        ) {
            String fileName = indexBufferedReader.readLine();
            while (fileName != null) {

                try (
                        InputStream fileReader = getClass().getClassLoader().getResourceAsStream("components/" + fileName);
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader));
                ) {
                    tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
                    }));
                }

                fileName = indexBufferedReader.readLine();
            }

        } catch (Exception e) {
            return ("AAAA ERRORE");
        }
        Card cardToBePrinted = tmp.get(0);


    /*
    //NOTA: INIZIO ZONA TEMPORANEA PER TESTING, AL SUO POSTO VA LA RIGA QUA SOPRA
    String stdPath = "src/main/resources/cards";
    ArrayList<Card> tmp = new ArrayList<>();
    ObjectMapper mapper = new ObjectMapper();
    try (
            FileReader reader = new FileReader(stdPath + "/" + "planetsCards.json");
            BufferedReader bufferedReader = new BufferedReader(reader);
    ) {
        tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
        }));
    } catch (Exception e) {
        return ("AAAA ERRORE");
    }

    Card cardToBePrinted = tmp.get(0);
    //FINE ZONA TEMPORANEA

     */

        cardToBePrinted.accept(printVisitor);

        finalAttributes = printVisitor.getAttributes();
        //calcolo la larghezza massima della carta
        for (String line : finalAttributes) {
            if (line.length() > maxLineLenght) {
                maxLineLenght = line.length();
            }
        }
        maxLineLenght = maxLineLenght + 4;

        //creo le righe una per volta, e le inserisco in fila dentro lo StringBuilder
        finalOutput.append(SPACE);
        for (int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(SPACE).append(NEWLINE);

        finalOutput.append(SLASH);
        for (int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(BACKSLASH).append(NEWLINE);

        finalOutput.append(VERTICAL_LINE);
        currentLineLength = finalAttributes.getFirst().length();
        totalSpace = maxLineLenght - currentLineLength;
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
        for (int i = 0; i < maxLineLenght; i++) {
            finalOutput.append(SPACE);
        }
        finalOutput.append(VERTICAL_LINE);
        finalOutput.append(NEWLINE);

        for (int i = 1; i < finalAttributes.size(); i++) {
            String currentLine = finalAttributes.get(i);
            currentLineLength = currentLine.length();
            totalSpace = maxLineLenght - currentLineLength;
            finalOutput.append(VERTICAL_LINE);

            for (int j = 0; j < totalSpace / 2; j++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(finalAttributes.get(i));

            for (int j = 0; j < totalSpace - (totalSpace / 2) - 3; j++) {
                finalOutput.append(SPACE);
            }
            finalOutput.append(TAB);
            finalOutput.append(VERTICAL_LINE);
            finalOutput.append(NEWLINE);
        }

        finalOutput.append(BACKSLASH);
        for (int i = 0; i < maxLineLenght; i++) {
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

}
