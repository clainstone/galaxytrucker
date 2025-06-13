package it.polimi.ingsw.client;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * The ViewModelUpdater class is responsible for managing updates to the local model
 * on the client side based on server-side changes reflected in the MessageBean. It
 * executes synchronized updates to components such as the game state, player details,
 * component pool, event registry
 */
public class ViewModelUpdater {

    public static ViewModelUpdater instance;
    private static final Logger logger = LogManager.getLogger(ViewModelUpdater.class);
    public ClientController clientController;
    private MessageBean messageBean;
    private CommandRegistry arrivedCommandRegistry;
    private StatusCode statusCode;
    private Integer messageID;
    private PlayerStateName playerStateName;
    private String arrivedPrompt;
    private ArrayList<Event> eventsToBeShown;

    private ViewModelUpdater(ClientController clientController) {
        this.clientController = clientController;
    }

    public static ViewModelUpdater getInstance() {
        if(instance==null) throw new RuntimeException("ViewModelUpdater not initialized");
        else return instance;
    }

    public static void start(ClientController clientController) {
      instance = new ViewModelUpdater(clientController);
    }


    /**
     * Updates various components and synchronized data within the LocalModel.
     * This method ensures that all critical aspects of the game state are refreshed
     * by invoking a series of private update operations. The updates include game state,
     * player details, component pool, context information, ships, attribute extractors,
     * and flight boards. The method is synchronized on the LocalModel to maintain thread safety
     * during the update process.
     */
    public void update(MessageBean messageBean) {
        this.messageBean = messageBean;
        try {
            synchronized (LocalModel.getInstance()) {
                updateAllGame();
                updatePlayer();
                updateComponentPool();
                updateGameContextBean();
                //triggerTimer();
                updateAttributeExtractorVisitor();
                updateFlightBoard();
                singlePlayerUpdate();
                updateEventRegistry();
                displayUpdate();
                reset();
                //Used to inspect performances
                //TUIClientController.getCommandProfiler().profile(messageBean.getMessageId());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Informs the player client to display the help message associated with the player's current state.
     */
    private void displayUpdate() {
        clientController.displayUpdate(arrivedPrompt, playerStateName, arrivedCommandRegistry, statusCode, messageID);
    }

    /**
     * Resets the local game model and event registry in the LocalModel if a disconnect action
     * is indicated by the MessageBean.
     */
    private void reset() {
        if (messageBean.getDisconnect() != null && messageBean.getDisconnect()) {
            LocalModel.getInstance().setGame(null);
            LocalModel.getInstance().setEventRegistry(new EventRegistry());
        }
        this.playerStateName = null;
        this.arrivedPrompt = null;
        this.arrivedCommandRegistry = null;
        this.statusCode = null;
        this.messageID = null;
    }

    /**
     * Updates the local event registry with the event list coming from the server
     */
    private void updateEventRegistry() {
        EventRegistry eventRegistry = messageBean.getEventRegistry();
        if (eventRegistry != null) {
            LocalModel.getInstance().setEventRegistry(eventRegistry);
            return;
        }
        ArrayList<Event> eventList = messageBean.getEventList();
        if (eventList != null && !eventList.isEmpty()) {
            eventsToBeShown = eventList;
            EventRegistry localEventRegistry = LocalModel.getInstance().getEventRegistry();
            if (localEventRegistry == null) {
                localEventRegistry = new EventRegistry();
                LocalModel.getInstance().setEventRegistry(localEventRegistry);

            }
            for (Event event : eventsToBeShown) {
                localEventRegistry.addEvent(event);
            }

        } else eventsToBeShown = null;
    }


    /**
     * Updates the instance of the local flight board.
     */
    private void updateFlightBoard() {
        if (LocalModel.getInstance().getGame() != null) {
            if (messageBean.getFlightBoard() != null) {
                FlightBoard flightBoard = messageBean.getFlightBoard();
                flightBoard.toEntity();
                Game game = LocalModel.getInstance().getGame();
                game.setFlightBoard(flightBoard);
            }
        }
    }

    /**
     * Updates the reference of the local attributeExtractorVisitor.
     */
    private void updateAttributeExtractorVisitor() {
        if (LocalModel.getInstance().getGame() != null) {
            if (messageBean.getAttributeExtractorVisitor() != null) {
                Game game = LocalModel.getInstance().getGame();
                game.setAttributeExtractorVisitor(messageBean.getAttributeExtractorVisitor());
            }
        }
    }


    /**
     * Updates the GameContextBean reference coming from the server-side model.
     */
    private void updateGameContextBean() {
        if (LocalModel.getInstance().getGame() != null) {
            GameContextBean gameContextBean = messageBean.getGameContextBean();
            if (gameContextBean != null) {
                gameContextBean.toEntity();
                Game game = LocalModel.getInstance().getGame();
                game.setGameContextBean(gameContextBean);
            }
        }
    }


    /**
     * Updates the component pool by invoking a series of actions related to the modification of
     * uncovered tiles, covered tiles, and left components.
     */
    private void updateComponentPool() {
        if (LocalModel.getInstance().getGame() != null) {
            updateDrawnUncoveredTileAction();
            updateDrawnCoveredTileAction();
            updateLeftTileAction();
        }
    }


    /**
     * Updates the local component pool by removing the uncovered tile that was drawn.
     */
    private void updateDrawnUncoveredTileAction() {
        if (messageBean.getDrawnUncoveredTile() != null) {
            Game game = LocalModel.getInstance().getGame();
            ComponentPool componentPool = game.getComponentPool();
            try {
                componentPool.removeUncoveredComponent(messageBean.getDrawnUncoveredTile());
            } catch (NoSuchElementException e) {
                throw new RuntimeException("Error while removing uncovered tile", e);
            }
        }
    }

    /**
     * Updates the local component pool by removing the covered tile that was drawn.
     */
    private void updateDrawnCoveredTileAction() {
        if (messageBean.getDrawnCoveredTile() != null) {
            Game game = LocalModel.getInstance().getGame();
            ComponentPool componentPool = game.getComponentPool();
            try {
                componentPool.removeCoveredComponent(messageBean.getDrawnCoveredTile());
            } catch (NoSuchElementException e) {
                throw new RuntimeException("Error while removing covered tile", e);
            }
        }
    }

    /**
     * Updates the component pool with the left component that is not intended to be inserted in the ship.
     * This method checks if the left component retrieved from the message bean
     * is not null. If it is not null, the component is added to the list of
     * uncovered tiles in the game's component pool.
     */
    private void updateLeftTileAction() {
        if (messageBean.getLeftComponent() != null) {
            Game game = LocalModel.getInstance().getGame();
            FlightBoard flightBoard = game.getFlightBoard();
            flightBoard.addUncoveredTile(messageBean.getLeftComponent());
        }
    }
    /**
     * This method retrieves the updated player object from the {@code MessageBean} and synchronizes it
     * with the lists of active and defeated players in the game's current state.
     */
    private void updatePlayer() {
        if (LocalModel.getInstance().getGame() != null && messageBean.getPlayer() != null) {
            Game game = LocalModel.getInstance().getGame();
            Player updatedPlayer = messageBean.getPlayer();
            updatedPlayer.toEntity();
            ArrayList<Player> activePlayerList = game.getActivePlayerList();
            ArrayList<Player> defeatedPlayersList = game.getDefeatedPlayersList();

            for (int i = 0; i < activePlayerList.size(); i++) {
                if (activePlayerList.get(i).getNickname().equals(updatedPlayer.getNickname())) {
                    activePlayerList.set(i, updatedPlayer);
                    game.setActivePlayerList(activePlayerList);
                    return;
                }
            }
            for (int i = 0; i < defeatedPlayersList.size(); i++) {
                if (defeatedPlayersList.get(i).getNickname().equals(updatedPlayer.getNickname())) {
                    defeatedPlayersList.set(i, updatedPlayer);
                    game.setDefeatedPlayersList(defeatedPlayersList);
                    return;
                }
            }
            throw new RuntimeException("Race condition detected");
        }
    }


    /**
     * Updates all the local game state within the LocalModel.getInstance() using the latest game data from the MessageBean.
     * This is commonly used to send data at the beginning of the game or when a player reconnects after a crash.
     */
    private void updateAllGame() {
        if (messageBean.getGame() != null) {
            Game game = messageBean.getGame();
            game.toEntity();
            LocalModel.getInstance().setGame(game);
        }
    }


    /**
     * Updates the player-specific data if the message receiver matches the player's nickname.
     * This method verifies that the receiver of the {@code MessageBean} is not null. If the receiver matches
     * the nickname of the player associated with the {@code PlayerView}, the method updates the player's
     * with his private infos
     */
    private void singlePlayerUpdate() {

        if (messageBean.getPrivateInfoReceiver() != null && messageBean.getPrivateInfoReceiver().equals(clientController.getNickname())) {

            //The information in the messageBean is for the player associated with the playerView.
            setPlayerState();
            updateLastArrivedPrompt();
            updateCommandRegistry();
            updateStatusCode();
            updateMessageID();
        } else if (messageBean.getPrivateInfoReceiver() != null && !messageBean.getPrivateInfoReceiver().equals(clientController.getNickname())) {

            //The information in the messageBean is not for the player associated with the playerView.
            this.playerStateName = null;
            this.arrivedPrompt = null;
            this.arrivedCommandRegistry = null;
            this.statusCode = null;
            this.messageID = null;
        }
        //If messageBean.isPromptForAll() returns true all players should see that prompt.
        if (messageBean.isPromptForAll() != null && messageBean.isPromptForAll()) {
            updateLastArrivedPrompt();
        }
    }

    /**
     * Updates the player's client with the latest prompt received from the server.
     * This method retrieves the prompt from the {@code MessageBean} object and, if not null,
     * saves it in the state variable of this class.
     */
    private void updateLastArrivedPrompt() {
        arrivedPrompt = messageBean.getPrompt();

    }

    /**
     * Updates the player's state based on the information available in the associated message bean.
     * The method retrieves the player's new state from the message bean and, if not null, saves it in the
     * state variable of this class.
     */
    private void setPlayerState() {
        PlayerStateName playerStateName = messageBean.getPlayerStateName();
        if (playerStateName != null) {
            this.playerStateName = messageBean.getPlayerStateName();
        } else {
            this.playerStateName = null;
        }
    }

    /**
     * Updates the command registry associated with the player's client using the latest data
     * from the message bean.
     * This method retrieves the command registry from the message bean and, if not null,
     * saves it in the state variable of this class. When the update process is ended, this information
     * is passed to the {@code TUIClientController} object associated with the player's client.
     */
    private void updateCommandRegistry() {
        arrivedCommandRegistry = messageBean.getCommandRegistry();
    }


    /**
     * Updates the state variable of this class associated with the status code of every player request with the value
     * present in the message bean. If null, let it as null.
     */
    private void updateStatusCode() {
        this.statusCode = messageBean.getStatusCode();
    }

    private void updateMessageID() {
        this.messageID = messageBean.getMessageId();
    }


}
