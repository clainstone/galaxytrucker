package it.polimi.ingsw.view;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * The ViewModelUpdater class is responsible for synchronizing the internal game state
 * with the player's view. It's
 */
public class ViewModelUpdater {
    private static Logger logger = LogManager.getLogger(ViewModelUpdater.class);

    private PlayerView playerView;
    private final ViewModel viewModel;
    private MessageBean messageBean;
    private LightPlayerState lightPlayerState;
    private CommandRegistry arrivedCommandRegistry;
    private StatusCode statusCode;
    private Integer messageID;
    private PlayerStateName playerStateName;
    private String arrivedPrompt;
    private ArrayList<Event> eventsToBeShown;

    public ViewModelUpdater(PlayerView playerView, ViewModel viewModel, MessageBean messageBean, LightPlayerState lightPlayerState) {
        this.playerView = playerView;
        this.viewModel = viewModel;
        this.messageBean = messageBean;
        this.lightPlayerState = lightPlayerState;
    }

    /**
     * Updates various components and synchronized data within the ViewModel.
     * This method ensures that all critical aspects of the game state are refreshed
     * by invoking a series of private update operations. The updates include game state,
     * player details, component pool, context information, ships, attribute extractors,
     * and flight boards. The method is synchronized on the ViewModel to maintain thread safety
     * during the update process.
     */
    public void update() {
        try {
            synchronized (playerView) {
                updateAllGame();
                updatePlayer();
                updateComponentPool();
                updateGameContextBean();
                //triggerTimer();
                updateAttributeExtractorVisitor();
                updateFlightBoard();
                singlePlayerUpdate();
                updateEventRegistry();
                resetIfDisconnect();

                displayUpdate();

                //Used to inspect performances
                //lightPlayerState.getCommandProfiler().profile(messageBean.getMessageId());
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    /**
     * Informs the player view to display the help message associated with the player's current state.
     */
    private void displayUpdate(){

        lightPlayerState.displayUpdate(arrivedPrompt, playerStateName, arrivedCommandRegistry, statusCode, messageID, eventsToBeShown);
    }

    /**
     * Resets the local game model and event registry in the ViewModel if a disconnect action
     * is indicated by the MessageBean.
     */
    private void resetIfDisconnect(){

        //Initialize the local game model and event registry if the disconnect action is indicated by the MessageBean.
        if(messageBean.getDisconnect()!=null && messageBean.getDisconnect()){
            viewModel.setGame(null);
            viewModel.setEventRegistry(new EventRegistry());
        }
    }

    /**
     * Updates the local event registry with the event list coming from the server
     */
    private void updateEventRegistry(){
        EventRegistry eventRegistry = messageBean.getEventRegistry();
        if(eventRegistry!=null){
            viewModel.setEventRegistry(eventRegistry);
            logger.debug("Set event registry size" + eventRegistry.getEvents().size());
            return;
        }
        ArrayList<Event> eventList = messageBean.getEventList();
        if(eventList!=null && !eventList.isEmpty()){
            eventsToBeShown = eventList;
            EventRegistry localEventRegistry = viewModel.getEventRegistry();
            if(localEventRegistry==null){
                localEventRegistry = new EventRegistry();
                viewModel.setEventRegistry(localEventRegistry);

            }
            for(Event event: eventsToBeShown){
                localEventRegistry.addEvent(event);
            }

        }
        else eventsToBeShown = null;
    }



    /**
     * Updates the instance of the local flight board.
     */
    private void updateFlightBoard() {
        if(viewModel.getGame()!=null) {
            if (messageBean.getFlightBoard() != null) {
                FlightBoard flightBoard = messageBean.getFlightBoard();
                flightBoard.toEntity();
                Game game = viewModel.getGame();
                game.setFlightBoard(flightBoard);
            }
        }
    }

    /**
     * Updates the reference of the local attributeExtractorVisitor.
     */
    private void updateAttributeExtractorVisitor() {
        if(viewModel.getGame()!=null) {
            if (messageBean.getAttributeExtractorVisitor() != null) {
                Game game = viewModel.getGame();
                game.setAttributeExtractorVisitor(messageBean.getAttributeExtractorVisitor());
            }
        }
    }


    /**
     * Updates the GameContextBean reference coming from the server-side model.
     */
    private void updateGameContextBean() {
        if(viewModel.getGame()!=null){
        GameContextBean gameContextBean = messageBean.getGameContextBean();
        if (gameContextBean != null) {
            gameContextBean.toEntity();
            Game game = viewModel.getGame();
            game.setGameContextBean(gameContextBean);
        }
        }
    }


    /**
     * Updates the component pool by invoking a series of actions related to the modification of
     * uncovered tiles, covered tiles, and left components.
     */
    private void updateComponentPool() {
        if(viewModel.getGame()!=null) {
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
            Game game = viewModel.getGame();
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
            Game game = viewModel.getGame();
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
            Game game = viewModel.getGame();
            FlightBoard flightBoard = game.getFlightBoard();
            flightBoard.addUncoveredTile(messageBean.getLeftComponent());
        }
    }


    /**
     * This method retrieves the updated player object from the {@code MessageBean} and synchronizes it
     * with the lists of active and defeated players in the game's current state.
     */
    /**
     * This method retrieves the updated player object from the {@code MessageBean} and synchronizes it
     * with the lists of active and defeated players in the game's current state.
     */
    private void updatePlayer() {
        if (viewModel.getGame() != null && messageBean.getPlayer() != null) {
            Game game = viewModel.getGame();
            Player updatedPlayer = messageBean.getPlayer();
            updatedPlayer.toEntity();
            ArrayList<Player> activePlayerList = game.getActivePlayerList();
            ArrayList<Player> defeatedPlayersList = game.getDefeatedPlayersList();

            for (int i = 0; i < activePlayerList.size(); i++) {
                if (activePlayerList.get(i).getNickname().equals(updatedPlayer.getNickname())) {
                    activePlayerList.set(i, updatedPlayer);
                    game.setActivePlayerList( activePlayerList );
                    return;
                }
            }
            for (int i = 0; i < defeatedPlayersList.size(); i++) {
                if (defeatedPlayersList.get(i).getNickname().equals(updatedPlayer.getNickname())) {
                    defeatedPlayersList.set(i, updatedPlayer);
                    game.setDefeatedPlayersList( defeatedPlayersList );
                    return;
                }
            }
            throw new RuntimeException("Race condition detected");
        }
    }


    /**
     * Updates all the local game state within the ViewModel using the latest game data from the MessageBean.
     * This is commonly used to send data at the beginning of the game or when a player reconnects after a crash.
     */
    private void updateAllGame() {
        if (messageBean.getGame() != null) {
            Game game = messageBean.getGame();
            game.toEntity();
            viewModel.setGame(game);
        }
    }


    /**
     * Updates the player-specific data if the message receiver matches the player's nickname.
     * This method verifies that the receiver of the {@code MessageBean} is not null. If the receiver matches
     * the nickname of the player associated with the {@code PlayerView}, the method updates the player's
     * with his private infos
     *
     */
    private void singlePlayerUpdate() {

        if (messageBean.getPromptReceiver()!=null && messageBean.getPromptReceiver().equals(playerView.getNickname())) {

            //The information in the messageBean is for the player associated with the playerView.
            setPlayerState();
            updateLastArrivedPrompt();
            updateCommandRegistry();
            updateStatusCode();
            updateMessageID();
        }
        else if(messageBean.getPromptReceiver()!=null && !messageBean.getPromptReceiver().equals(playerView.getNickname())){

            //The information in the messageBean is not for the player associated with the playerView.
            this.playerStateName = null;
            this.arrivedPrompt = null;
            this.arrivedCommandRegistry = null;
            this.statusCode = null;
            this.messageID = null;
        }
        //If messageBean.isPromptForAll() returns true all players should see that prompt.
        if (messageBean.isPromptForAll()!=null && messageBean.isPromptForAll()) {
            updateLastArrivedPrompt();
        }
    }

    /**
     * Updates the player's view with the latest prompt received from the server.
     * This method retrieves the prompt from the {@code MessageBean} object and, if not null,
     * saves it in the state variable of this class.
     */
    private void updateLastArrivedPrompt() {
        String prompt = messageBean.getPrompt();
        if(prompt!=null){
            arrivedPrompt = prompt;
        }
        else{
            arrivedPrompt = null;
        }

    }

    /**
     * Updates the player's state based on the information available in the associated message bean.
     * The method retrieves the player's new state from the message bean and, if not null, saves it in the
     * state variable of this class.
     */
    private void setPlayerState() {
        PlayerStateName playerStateName = messageBean.getPlayerStateName();
        if(playerStateName!=null) {
            this.playerStateName = messageBean.getPlayerStateName();
        }
        else{
            this.playerStateName = null;
        }
    }

    /**
     * Updates the command registry associated with the player's view using the latest data
     * from the message bean.
     * This method retrieves the command registry from the message bean and, if not null,
     * saves it in the state variable of this class. When the update process is ended, this information
     * is passed to the {@code LightPlayerState} object associated with the player's view.
     */
    private void updateCommandRegistry() {
        CommandRegistry commandRegistry = messageBean.getCommandRegistry();
        if(commandRegistry!=null) {
            arrivedCommandRegistry = commandRegistry;
        }
        else{
            arrivedCommandRegistry = null;
        }
    }


    /**
     * Updates the state variable of this class associated with the status code of every player request with the value
     * present in the message bean. If null, let it as null.
     */
    private void updateStatusCode(){
        StatusCode statusCode = messageBean.getStatusCode();
        if(statusCode!=null){
            this.statusCode = statusCode;
        }
        else{
            this.statusCode = null;
        }
    }

    private void updateMessageID(){
        Integer messageID = messageBean.getMessageId();
        if(messageID!=null){
            this.messageID = messageID;
        }
        else{
            this.messageID = null;
        }
    }


}
