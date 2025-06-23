package it.polimi.ingsw.utilsTest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.utils.EventRegistry;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;


public class TestUtils {

    /**
     * Load a JSON Ship
     */
    public static Ship loadShipFromJson(String path) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new Jdk8Module());

        InputStream resource = TestUtils.class.getClassLoader().getResourceAsStream(path);
        List<List<ShipComponent>> jsonGrid = mapper.readValue(resource, new TypeReference<>() {});

        Ship ship = new Ship( false);
        for (int y = 0; y < jsonGrid.size(); y++) {
            for (int x = 0; x < jsonGrid.get(y).size(); x++) {
                it.polimi.ingsw.model.components.ShipComponent component = jsonGrid.get(y).get(x);
                if (component != null) {
                    component.setCoordinates(new Coordinates(x, y));
                    ship.setComponentAt(new Coordinates(x, y), component);
                }
            }
        }
        return ship;
    }

    /**
     * Create a Player and a Ship empty
     */
    public static Player createPlayer(String nickname) {
        Player p = new Player(nickname, false);
        p.setShip(new Ship(false));
        return p;
    }

    /**
     * Create a Game with a single Player
     */
    public static Game createGameWithOnePlayer(Player player, RocketColor availableColor) {
        Game game = new Game();
        game.setActivePlayerList(new ArrayList<>(List.of(player)));
        game.setDefeatedPlayersList(new ArrayList<>());
        game.setPlayer(player);

        GameContextBean context = new GameContextBean();
        context.setRemainingRocketColor(new ArrayList<>(List.of(availableColor)));
        game.setGameContextBean(context);

        FlightBoard board = new FlightBoard(false, game);
        game.setFlightBoard(board);

        return game;
    }

    /**
     * Create a Game with Players
     */
    public static Game createGame(List<Player> players, List<RocketColor> availableColors) {
        Game game = new Game();
        game.setActivePlayerList(new ArrayList<>(players));
        game.setDefeatedPlayersList(new ArrayList<>());
        game.setPlayer(players.getFirst());

        GameContextBean context = new GameContextBean();
        context.setRemainingRocketColor(new ArrayList<>(availableColors));
        game.setGameContextBean(context);

        FlightBoard board = new FlightBoard(false, game);
        game.setFlightBoard(board);

        return game;
    }

    /**
     * Create an InputCommand
     */
    public static InputCommand createInputCommand(CommandName commandName, String... attributes) {
        InputCommand cmd = new InputCommand();
        cmd.setCommand(commandName);
        cmd.setAttributes(String.join(" ", attributes));
        return cmd;
    }

    /**
     * Create a GameController
     */
    public static GameController createFakeGameController(Game game) {
        Server fakeServer = mock(Server.class);
        GameController controller = new GameController(fakeServer);
        controller.setGame(game);

        EventRegistry fakeRegistry = mock(EventRegistry.class);
        TurnHandlerContainer fakeTurnHandler = mock(TurnHandlerContainer.class);

        controller.setEventRegistry(fakeRegistry);
        controller.setTurnHandlerContainer(fakeTurnHandler);

        return controller;
    }

    public static List<ShipComponent> loadComponentsFromJson(String path) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new Jdk8Module());

        InputStream resource = TestUtils.class.getClassLoader().getResourceAsStream(path);
        if (resource == null) {
            System.err.println("Impossibile caricare: " + path);
            throw new FileNotFoundException("File non trovato: " + path);
        }

        return mapper.readValue(resource, new TypeReference<>() {});
    }

    public static void populateCoveredPoolFromJson(Game game) throws Exception {
        List<String> componentFiles = List.of(
                "components/alienmodules.json",
                "components/batteries.json",
                "components/cabin.json",
                "components/cannons.json",
                "components/cargobay.json",
                "components/engines.json",
                "components/shields.json",
                "components/structuralmodules.json"
        );

        List<ShipComponent> allComponents = new ArrayList<>();
        for (String file : componentFiles) {
            allComponents.addAll(loadComponentsFromJson(file));
        }

        game.getFlightBoard().getComponentPool().getCoveredTiles().addAll(allComponents);
    }

    public static ShipComponent createShipComponent(int type) {
        ShipComponent component;
        switch (type % 6) {
            case 0:
                component = new Cannon();
                component.setId("TEST-CANNON");
            case 1:
                component = new Engine();
                component.setId("TEST-ENGINE");
            case 2:
                component = new AlienModule();
                component.setId("TEST-ALIEN");
            case 3:
                component = new CargoBay();
                component.setId("TEST-CARGOBAY");
            case 4:
                component = new Shield();
                component.setId("TEST-SHIELD");
            case 5:
                component = new StructuralModule();
                component.setId("TEST-STRUCT");
            default:
                component = new Cabin();
                component.setId("TEST-CABIN");
        }
        component.setIsSoldered(false);
        component.setCanBePutBack(true);
        return component;
    }
}

