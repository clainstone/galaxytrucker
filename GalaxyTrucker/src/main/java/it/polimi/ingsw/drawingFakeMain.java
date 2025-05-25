package it.polimi.ingsw;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Deck.Deck;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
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
    private final String EQUAL = "=";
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
    private final String ASTRONAUT = "\uD83D\uDC68" + "\u200D" + "\uD83D\uDE80";
    private final String BATTERY = "\uD83D\uDD0B";
    private final String ROCKET = "\uD83D\uDE80";
    private final String CROSS_MARK = "\u274C";

    private final String RED_BACKGROUND = "\u001B[41m";
    private final String GREEN_BACKGROUND = "\u001B[42m";
    private final String YELLOW_BACKGROUND = "\u001B[43m";
    private final String BLUE_BACKGROUND = "\u001B[44m";
    private final String PURPLE_BACKGROUND = "\u001B[45m";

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

    private Card createCard(int i) {
        //Add the path to the index
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream indexReader = getClass().getClassLoader().getResourceAsStream("cards/index.txt");
             BufferedReader indexBufferedReader = new BufferedReader(new InputStreamReader(indexReader))
        ) {
            String fileName = indexBufferedReader.readLine();
            while (fileName != null) {

                try (
                        InputStream fileReader = getClass().getClassLoader().getResourceAsStream("cards/" + fileName);
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader));
                ) {
                    tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
                    }));
                }

                fileName = indexBufferedReader.readLine();
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return tmp.get(i);
    }

    private Deck createDeck() {
        ArrayList<Card> cards = new ArrayList<>();
        cards.add(createCard(6));
        cards.add(createCard(20));
        cards.add(createCard(8));
        cards.add(createCard(30));

        Deck tmp = new Deck();
        tmp.setCards(cards);
        return tmp;
    }

    private ShipComponent createShipComponent(int i) {
        //Add the path to the index
        ArrayList<ShipComponent> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream indexReader = getClass().getClassLoader().getResourceAsStream("components/index.txt");
             BufferedReader indexBufferedReader = new BufferedReader(new InputStreamReader(indexReader))
        ) {
            String fileName = indexBufferedReader.readLine();
            while (fileName != null) {

                try(
                        InputStream fileReader = getClass().getClassLoader().getResourceAsStream("components/" + fileName);
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader))
                ) {
                    tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<ShipComponent>>() {
                    }));
                }

                fileName = indexBufferedReader.readLine();
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return tmp.get(i);
    }

    public String printCurrentCard(String attributes) {
        PrintVisitor printVisitor = new PrintVisitor();
        int maxLineLength = 0;
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> finalAttributes;
        int currentLineLength;
        int totalSpace;

        // Card cardToBePrinted = viewModel.getGame().getGameContextBean().getCurrentCard();

        //RIGA TEMPORANEA
        Card cardToBePrinted = this.createCard(10);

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
        //inoltre, non riesco a capire come centrare le scritte
        //(anche qui discorso analogo, posso centrarle se tengo come riferimento un tipo specifico di carta, ma non un solo codice per tutte)
    }

    public String printSpecificCard(Card cardToBePrinted) {
        PrintVisitor printVisitor = new PrintVisitor();
        int maxLineLength = 0;
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> finalAttributes;
        int currentLineLength;
        int totalSpace;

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
    }

    private ArrayList<String> transformStringToArray(String stringToBeChanged) {
        ArrayList<String> transformedString = new ArrayList<>(Arrays.asList(stringToBeChanged.split("\n")));
        return transformedString;
    }

    private int getStringLengthWithoutANSI(String str) {
        return str.replaceAll("(\\x9B|\\x1B\\[)[0-?]*[ -\\/]*[@-~]", "").length();
    }

    public String printEmptyGridSquare(boolean isNotForbidden) {
        StringBuilder tmpOutput = new StringBuilder();
        int width = 21;
        int height = 8;

        //stampo la prima riga, uguale in entrambe le situazioni
        tmpOutput.append(printLine1());

        //stampo la seconda riga, uguale in entrambe le situazioni
        tmpOutput.append(VERTICAL_LINE);
        for(int i = 0; i < width; i++) {
            tmpOutput.append(SPACE);
        }
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        //stampo le altre righe, che variano se la coordinata in cui va inserito questo riquadro è proibita o meno
        if(isNotForbidden) {
            for(int i = 2; i < height-1; i++) {
                tmpOutput.append(VERTICAL_LINE);
                for(int j = 0; j < width; j++) {
                    tmpOutput.append(SPACE);
                }
                tmpOutput.append(VERTICAL_LINE).append(NEWLINE);
            }
        } else {

            //stampo la riga 3
            tmpOutput.append(VERTICAL_LINE);
            for(int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + BACKSLASH + RESET);
            for(int i = 0; i < 3; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + SLASH + RESET);
            for(int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 4
            tmpOutput.append(VERTICAL_LINE);
            for(int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + BACKSLASH + RESET);
            tmpOutput.append(SPACE);
            tmpOutput.append(RED + SLASH + RESET);
            for(int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 5
            tmpOutput.append(VERTICAL_LINE);
            for(int i = 0; i < 10; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + "X" + RESET);
            for(int i = 0; i < 10; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 6
            tmpOutput.append(VERTICAL_LINE);
            for(int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + SLASH + RESET);
            tmpOutput.append(SPACE);
            tmpOutput.append(RED + BACKSLASH + RESET);
            for(int i = 0; i < 9; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

            //stampo la riga 7
            tmpOutput.append(VERTICAL_LINE);
            for(int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + SLASH + RESET);
            for(int i = 0; i < 3; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(RED + BACKSLASH + RESET);
            for(int i = 0; i < 8; i++) {
                tmpOutput.append(SPACE);
            }
            tmpOutput.append(VERTICAL_LINE).append(NEWLINE);
        }

        //stampo l'ottava riga, uguale in entrambe le situazioni
        tmpOutput.append(VERTICAL_LINE);
        for(int i = 0; i < width; i++) {
            tmpOutput.append(UNDERLINE);
        }
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

    public String printHandDeck(String attributes) {
        ArrayList<ArrayList<String>> multipleFinalLines = new ArrayList<>();
        ArrayList<Integer> maxLineLengths = new ArrayList<>();
        ArrayList<Integer> maxCardHeight = new ArrayList<>();
        StringBuilder finalOutput = new StringBuilder();
        int maxHeightIndex = 0;

        //AREA TEMPORANEA
        Deck deckToBePrinted = this.createDeck();
        //FINE AREA TEMPORANEA

        for (Card currentCard : deckToBePrinted.getCards()) {
            String cardLines = printSpecificCard(currentCard);
            ArrayList<String> finalLines = transformStringToArray(cardLines);
            multipleFinalLines.add(finalLines);
        }

        //calcolo la larghezza delle singole carte
        for (ArrayList<String> finalLines : multipleFinalLines) {
            maxLineLengths.add(finalLines.getFirst().length());
        }

        //calcolo l'altezza massima delle carte (in numero di righe)
        for (int i = 0; i < multipleFinalLines.size(); i++) {
            maxCardHeight.add(multipleFinalLines.get(i).size());
        }

        //calcolo l'indice della carta con più righe
        for (int i = 0; i < multipleFinalLines.size(); i++) {
            if (maxCardHeight.get(i) > maxCardHeight.get(maxHeightIndex)) {
                maxHeightIndex = i;
            }
        }

        for(int j = 0; j < maxCardHeight.get(maxHeightIndex); j++) {
            for (int i = 0; i < multipleFinalLines.size(); i++) {
                if(j >= maxCardHeight.get(i)) {
                    for(int k = 0; k < maxLineLengths.get(i); k++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    finalOutput.append(multipleFinalLines.get(i).get(j));
                }
                finalOutput.append(SPACE + SPACE);
            }
            finalOutput.append(NEWLINE);
        }

        return finalOutput.toString();
    }

    public String printComponent(String attributes) {
        StringBuilder finalOutput = new StringBuilder();

        //AREA TEMPORANEA
        ShipComponent component = createShipComponent(142);
        //FINE AREA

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
        |    _____________    |
        | |                 | |
        | |                 | |
        | |     Shield      | |
        | |                 | |
        | |  _____________  | |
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

    private String printLine2(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;
        Side north = component.getNorth();
        Side east = component.getEast();
        Side west = component.getWest();

        //inizio a costruire la seconda riga
        tmpOutput.append(VERTICAL_LINE);

        //Gli unici Side laterali che vengono anche disegnati sulla prima riga sono il "dietro" dei motori doppi
        if (west.getType() == SideType.ENGINE_BACK && component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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

        if (east.getType() == SideType.ENGINE_BACK && component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
            tmpOutput.append(YELLOW + SLASH + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //aggiungo il bordo destro
        tmpOutput.append(VERTICAL_LINE).append(NEWLINE);

        return tmpOutput.toString();
    }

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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.TOP)) {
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
                    if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    tmpOutput.append(YELLOW + SLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(YELLOW + BACKSLASH + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    tmpOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + YELLOW + SLASH + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    tmpOutput.append(YELLOW + BACKSLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        if(finalAttributes.size() == 3) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    tmpOutput.append(SPACE + YELLOW + SLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    tmpOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(YELLOW + SLASH + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    tmpOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    tmpOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.LEFT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //disegno il resto della settima riga, che varia in base a quale sia il Side south
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.BOTTOM)) {
            tmpOutput.append(SPACE);
            for (int i = 4; i < length - 4; i++) {
                tmpOutput.append(GREEN + UNDERLINE + RESET);
            }
            tmpOutput.append(SPACE);
        } else {
            switch (south.getType()) {
                case CANNON_HEAD:
                    if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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
                    if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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
        if(component.getLoadType() == LoadType.SHIELD && ((Shield) component).getProtectedDirections().contains(Direction.RIGHT)) {
            tmpOutput.append(GREEN + VERTICAL_LINE + RESET);
        } else {
            tmpOutput.append(SPACE);
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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

    private String printLine8(ShipComponent component) {
        StringBuilder tmpOutput = new StringBuilder();
        int length = 21;
        Side east = component.getEast();
        Side west = component.getWest();
        Side south = component.getSouth();

        //passo a costruire l'ultima riga
        tmpOutput.append(VERTICAL_LINE);
        for (int i = 0; i < 4; i++) {
            tmpOutput.append(UNDERLINE);
        }

        //costruisco la parte centrale, che si basa sul Side south
        switch (south.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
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
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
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

    public String oldPrintComponent(String attributes) {
        PrintVisitor printVisitor = new PrintVisitor();
        StringBuilder finalOutput = new StringBuilder();
        ArrayList<String> finalAttributes = new ArrayList<>();
        int length = 21;
        int currentLineLength;
        int totalSpace;
        int currentLineCounter = 0;
        //AREA TEMPORANEA
        ShipComponent component = createShipComponent(70);
        //FINE AREA TEMPORANEA
        Side north = component.getNorth();
        Side south = component.getSouth();
        Side east = component.getEast();
        Side west = component.getWest();

        component.accept(printVisitor);
        finalAttributes = printVisitor.getAttributes();

        //costruisco la prima riga, che è uguale per tutti i componenti, e per tutti i Side
        finalOutput.append(SPACE);
        for (int i = 0; i < length; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(SPACE).append(NEWLINE);

        //inizio a costruire la seconda riga
        finalOutput.append(VERTICAL_LINE);

        //Gli unici Side laterali che vengono anche disegnati sulla prima riga sono il "dietro" dei motori doppi
        if (west.getType() == SideType.ENGINE_BACK && component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
            finalOutput.append(YELLOW + BACKSLASH + RESET);
        } else {
            finalOutput.append(SPACE);
        }

        //disegno il resto della seconda riga, che varia in base a quale sia il Side north
        switch (north.getType()) {
            case SMOOTH:
                for (int i = 1; i < length - 1; i++) {
                    finalOutput.append(SPACE);
                }
                break;
            case SINGLE_CONNECTOR:
                for (int i = 0; i < 8; i++) {
                    finalOutput.append(SPACE);
                }

                finalOutput.append(VERTICAL_LINE + SPACE + VERTICAL_LINE);

                for (int i = 0; i < 8; i++) {
                    finalOutput.append(SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }

                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 9; i++) {
                    finalOutput.append(SPACE);
                }

                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }
                break;
            case UNIVERSAL_CONNECTOR:
                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }

                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }

                finalOutput.append(VERTICAL_LINE + SPACE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }

                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    for (int i = 0; i < 6; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 5; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 6; i++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }

                    for (int i = 0; i < 9; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 9; i++) {
                        finalOutput.append(SPACE);
                    }
                }
                break;
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(YELLOW + BACKSLASH);
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(SLASH + RESET + SPACE);

                    finalOutput.append(YELLOW + BACKSLASH);
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(SLASH + RESET);

                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(YELLOW + BACKSLASH);
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(SLASH + RESET);

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }
                }
                break;
            case SHIELD:
                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }

                for (int i = 4; i < length - 4; i++) {
                    finalOutput.append(GREEN + UNDERLINE + RESET);
                }

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(SPACE);
                }
                break;
        }

        if (east.getType() == SideType.ENGINE_BACK && component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
            finalOutput.append(YELLOW + SLASH + RESET);
        } else {
            finalOutput.append(SPACE);
        }

        //aggiungo il bordo destro
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

        //passo a costruire la terza riga
        finalOutput.append(VERTICAL_LINE);

        //continuo a costruirla passando ai primi 2 caratteri, che dipendono dal Side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case SHIELD:
                finalOutput.append(SPACE + GREEN + VERTICAL_LINE + RESET);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //passo a costruire la parte centrale della terza riga, che si basa sul Side north
        switch (north.getType()) {
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);
                    finalOutput.append(SPACE);
                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);
                    finalOutput.append(SPACE);
                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);

                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);
                    finalOutput.append(SPACE);
                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }
                }
                break;
            default:
                for (int i = 2; i < length - 2; i++) {
                    finalOutput.append(SPACE);
                }
                break;
        }

        //continuo a costruire la terza riga passando agli ultimi 2 caratteri (escluso il bordo), che dipendono dal Side east
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case SHIELD:
                finalOutput.append(GREEN + VERTICAL_LINE + RESET + SPACE);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

        //passo a costruire la quarta riga
        finalOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul Side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(YELLOW + SLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(YELLOW + BACKSLASH + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    finalOutput.append(YELLOW + "O" + RESET + PURPLE + EQUAL + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case SHIELD:
                finalOutput.append(SPACE + GREEN + VERTICAL_LINE + RESET);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        if (finalAttributes.size() == 3) {
            currentLineLength = getStringLengthWithoutANSI(finalAttributes.getFirst());
            totalSpace = (length - 4) - currentLineLength;

            for (int i = 0; i < totalSpace / 2; i++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(finalAttributes.getFirst());

            for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
                finalOutput.append(SPACE);
            }
            currentLineCounter++;
        } else {
            for (int i = 2; i < length - 2; i++) {
                finalOutput.append(SPACE);
            }
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + YELLOW + SLASH + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    finalOutput.append(PURPLE + EQUAL + RESET + YELLOW + "O" + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case SHIELD:
                finalOutput.append(GREEN + VERTICAL_LINE + RESET + SPACE);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

        //passo a costruire la quinta riga
        finalOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(YELLOW + BACKSLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    finalOutput.append(SPACE + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    finalOutput.append(YELLOW + "O" + RESET + PURPLE + EQUAL + RESET);
                }
                break;
            case SHIELD:
                finalOutput.append(SPACE + GREEN + VERTICAL_LINE + RESET);
                break;
            case SINGLE_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        currentLineLength = getStringLengthWithoutANSI(finalAttributes.get(currentLineCounter));
        totalSpace = (length - 4) - currentLineLength;

        for (int i = 0; i < totalSpace / 2; i++) {
            finalOutput.append(SPACE);
        }

        finalOutput.append(finalAttributes.get(currentLineCounter));

        for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
            finalOutput.append(SPACE);
        }
        currentLineCounter++;

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(SPACE + YELLOW + SLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    finalOutput.append(SPACE + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    finalOutput.append(PURPLE + EQUAL + RESET + YELLOW + "O" + RESET);
                }
                break;
            case SHIELD:
                finalOutput.append(GREEN + VERTICAL_LINE + RESET + SPACE);
                break;
            case SINGLE_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

        //passo a costruire la sesta riga
        finalOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(SPACE + YELLOW + VERTICAL_LINE + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(YELLOW + SLASH + RESET + SPACE);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    finalOutput.append(YELLOW + "O" + RESET + PURPLE + EQUAL + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case SHIELD:
                finalOutput.append(SPACE + GREEN + VERTICAL_LINE + RESET);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //passo agli altri caratteri, che si basano sul contenuto del componente, e quindi su finalAttributes
        if (finalAttributes.size() == 1) {
            for (int i = 2; i < length - 2; i++) {
                finalOutput.append(SPACE);
            }
        } else {
            currentLineLength = getStringLengthWithoutANSI(finalAttributes.getLast());
            totalSpace = (length - 4) - currentLineLength;

            for (int i = 0; i < totalSpace / 2; i++) {
                finalOutput.append(SPACE);
            }

            finalOutput.append(finalAttributes.getLast());

            for (int i = 0; i < totalSpace - (totalSpace / 2); i++) {
                finalOutput.append(SPACE);
            }
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(YELLOW + VERTICAL_LINE + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    finalOutput.append(PURPLE + EQUAL + RESET + YELLOW + "O" + RESET);
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case SHIELD:
                finalOutput.append(GREEN + VERTICAL_LINE + RESET + SPACE);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

        //passo a costruire la settima riga
        finalOutput.append(VERTICAL_LINE);

        //inizio dai primi 2 caratteri, che si basano sul side west
        switch (west.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(YELLOW + SLASH + RESET + SPACE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case SHIELD:
                finalOutput.append(SPACE + GREEN + VERTICAL_LINE + RESET);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //disegno il resto della settima riga, che varia in base a quale sia il Side south
        switch (south.getType()) {
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);
                    finalOutput.append(SPACE);
                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);
                    finalOutput.append(SPACE);
                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);

                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }

                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);
                    finalOutput.append(SPACE);
                    finalOutput.append(PURPLE + VERTICAL_LINE + RESET);

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }
                }
                break;
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(YELLOW + UNDERLINE + RESET);
                    }

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(SPACE);
                    }

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(YELLOW + UNDERLINE + RESET);
                    }

                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(SPACE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(YELLOW + UNDERLINE + RESET);
                    }

                    for (int i = 0; i < 7; i++) {
                        finalOutput.append(SPACE);
                    }
                }
                break;
            case SHIELD:
                for (int i = 0; i < 2; i++) {
                    finalOutput.append(SPACE);
                }

                for (int i = 4; i < length - 4; i++) {
                    finalOutput.append(GREEN + UNDERLINE + RESET);
                }

                for (int i = 0; i < 2; i++) {
                    finalOutput.append(SPACE);
                }
                break;
            default:
                for (int i = 2; i < length - 2; i++) {
                    finalOutput.append(SPACE);
                }
                break;
        }

        //passo agli ultimi 2 caratteri (escluso il bordo)
        switch (east.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(SPACE + YELLOW + BACKSLASH + RESET);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }
                    finalOutput.append(SPACE + SPACE);
                }
                break;
            case DOUBLE_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(EQUAL + EQUAL);
                break;
            case SHIELD:
                finalOutput.append(GREEN + VERTICAL_LINE + RESET + SPACE);
                break;
            default:
                finalOutput.append(SPACE + SPACE);
                break;
        }

        //aggiungo il bordo destro
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

        //passo a costruire l'ultima riga
        finalOutput.append(VERTICAL_LINE);
        for (int i = 0; i < 4; i++) {
            finalOutput.append(UNDERLINE);
        }

        //costruisco la parte centrale, che si basa sul Side south
        switch (south.getType()) {
            case ENGINE_BACK:
                if (component.getLoadType() == LoadType.ENGINE && ((Engine) component).getIsDouble()) {
                    finalOutput.append(UNDERLINE);

                    finalOutput.append(YELLOW + SLASH);
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(BACKSLASH + RESET);

                    finalOutput.append(UNDERLINE);

                    finalOutput.append(YELLOW + SLASH);
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(BACKSLASH + RESET);

                    finalOutput.append(UNDERLINE);
                } else {
                    if (component.getLoadType() != LoadType.ENGINE) {
                        throw new RuntimeException("Engine component expected");
                    }

                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(UNDERLINE);
                    }

                    finalOutput.append(YELLOW + SLASH);
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                    finalOutput.append(BACKSLASH + RESET);

                    for (int i = 0; i < 4; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                }
                break;
            case CANNON_HEAD:
                if (component.getLoadType() == LoadType.CANNON && ((Cannon) component).getIsDouble()) {
                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }

                    finalOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 5; i++) {
                        finalOutput.append(UNDERLINE);
                    }

                    finalOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 3; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                } else {
                    if (component.getLoadType() != LoadType.CANNON) {
                        throw new RuntimeException("Cannon component expected");
                    }

                    for (int i = 0; i < 6; i++) {
                        finalOutput.append(UNDERLINE);
                    }

                    finalOutput.append(YELLOW + "O" + RESET);

                    for (int i = 0; i < 6; i++) {
                        finalOutput.append(UNDERLINE);
                    }
                }
                break;
            case SINGLE_CONNECTOR:
                for (int i = 0; i < 5; i++) {
                    finalOutput.append(UNDERLINE);
                }

                finalOutput.append(VERTICAL_LINE);
                finalOutput.append(UNDERLINE);
                finalOutput.append(VERTICAL_LINE);

                for (int i = 0; i < 5; i++) {
                    finalOutput.append(UNDERLINE);
                }
                break;
            case DOUBLE_CONNECTOR:
                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 9; i++) {
                    finalOutput.append(UNDERLINE);
                }

                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);
                break;
            case UNIVERSAL_CONNECTOR:
                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(UNDERLINE);
                }

                finalOutput.append(VERTICAL_LINE);
                finalOutput.append(UNDERLINE);
                finalOutput.append(VERTICAL_LINE);

                for (int i = 0; i < 3; i++) {
                    finalOutput.append(UNDERLINE);
                }


                finalOutput.append(VERTICAL_LINE + VERTICAL_LINE);
                break;
            default:
                for (int i = 4; i < length - 4; i++) {
                    finalOutput.append(UNDERLINE);
                }
                break;
        }

        //aggiungo il bordo destro
        for (int i = 0; i < 4; i++) {
            finalOutput.append(UNDERLINE);
        }
        finalOutput.append(VERTICAL_LINE).append(NEWLINE);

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
        |    _____________    |
        | |                 | |
        | |                 | |
        | |     Shield      | |
        | |                 | |
        | |  _____________  | |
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
     * @deprecated
     */
    public String printHandCard(String attributes) {
        ArrayList<ArrayList<String>> multipleFinalAttributes = new ArrayList<>();
        ArrayList<Integer> maxLineLengths = new ArrayList<>();
        ArrayList<Integer> maxCardContentHeight = new ArrayList<>();
        StringBuilder finalOutput = new StringBuilder();
        int currentLineLength;
        int totalSpace;
        int maxHeightIndex = 0;

        /*

        //salvo il contenuto delle carte, già formattato, dentro un'opportuna struttura dati
        ArrayList<Player> playerList = viewModel.getGame().getActivePlayerList();
        for(int i = 0; i < playerList.size(); i++) {
            //NOTA: NON SONO SICURO SIA IL MODO GIUSTO DI LEGGERE "attributes"
            if(playerList.get(i).getNickname().equals(attributes)) {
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
*/

        //AREA TEMPORANEA
        Deck deckToBePrinted = this.createDeck();
        for (Card currentCard : deckToBePrinted.getCards()) {
            PrintVisitor currentPrintVisitor = new PrintVisitor();
            currentCard.accept(currentPrintVisitor);
            ArrayList<String> finalAttributes = currentPrintVisitor.getAttributes();
            multipleFinalAttributes.add(finalAttributes);
        }
        //FINE AREA TEMPORANEA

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


/*da qua in avanti non ho ancora deciso come fare.
  Potrei calcolare l'altezza delle varie carte, fare un metodo che stampa tutte le righe correttamente fino a che
  si arriva alla stessa altezza della prima carta (più specificatamente, dei contenuti della prima carta. Manca ancora l'ultima riga).
  Intanto, faccio un controllo sulle altre carte, e quando si raggiunge la loro altezza (faccio un if), allora per loro stampo la riga
  finale \_____/.
  Una volta finito questo grosso ciclo, stampo la riga finale per la prima carta, e poi rimane da gestire il caso in cui le altre carte
  non siano ancora finite o siano alte uguali.
  Potrei usare un if anche qua


*/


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
}