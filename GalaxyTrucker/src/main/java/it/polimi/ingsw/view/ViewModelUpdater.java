package it.polimi.ingsw.view;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.ComponentPool;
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

    public ViewModelUpdater(PlayerView playerView, ViewModel viewModel, MessageBean messageBean) {
        this.playerView = playerView;
        this.viewModel = viewModel;
        this.messageBean = messageBean;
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
        synchronized (playerView) {
            updateAllGame();
            updatePlayer();
            updateComponentPool();
            updateGameContextBean();
            updateShip();
            //triggerTimer();
            updateAttributeExtractorVisitor();
            updateFlightBoard();

            //Da continuare nel caso venissero aggiunti altri campi nel MessageBean.

            singlePlayerUpdate();
            logger.debug("Updating view model");
        }
    }
    /**
     * Updates the instance of the local flight board.
     */
    public void updateFlightBoard(){
        if(messageBean.getFlightBoard() != null){
            Game game = viewModel.getGame();
            game.setFlightBoard(messageBean.getFlightBoard());
        }
    }

    /**
     * Updates the reference of the local attributeExtractorVisitor.
     */
    private void updateAttributeExtractorVisitor(){
        if(messageBean.getAttributeExtractorVisitor() != null){
            Game game = viewModel.getGame();
            game.setAttributeExtractorVisitor(messageBean.getAttributeExtractorVisitor());
        }
    }


    /**
     * Updates the ship data of a specific player.
     */
    private void updateShip(){
        if(messageBean.getShip() != null){
           Game game = viewModel.getGame();
           if(messageBean.getReceiver() != null){
               try{
                   Player player = game.getPlayerByNickname(messageBean.getReceiver());
                   player.setShip(messageBean.getShip());
               }
               catch(NoSuchElementException e){
                   logger.error(e);
               }
           }
           else{
               logger.error("Receiver is null");
           }
        }
    }


    /**
     * Updates the GameContextBean reference coming from the server-side model.
     */
    private void updateGameContextBean() {
        GameContextBean gameContextBean = messageBean.getGameContextBean();
        if(gameContextBean != null) {
            Game game = viewModel.getGame();
            game.setGameContextBean(gameContextBean);
        }
    }


    /**
     * Updates the component pool by invoking a series of actions related to the modification of
     * uncovered tiles, covered tiles, and left components.
     */
    private void updateComponentPool() {
        updateDrawnUncoveredTileAction();
        updateDrawnCoveredTileAction();
        updateLeftTileAction();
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
                logger.error("Error while removing uncovered tile", e);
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
                componentPool.removeCoveredComponent(messageBean.getDrawnUncoveredTile());
            } catch (NoSuchElementException e) {
                logger.error("Error while removing covered tile", e);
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
        if(messageBean.getLeftComponent() != null) {
            Game game = viewModel.getGame();
            ComponentPool componentPool = game.getComponentPool();
            componentPool.addUncoveredTile(messageBean.getLeftComponent());
        }
    }


    /**
     * This method retrieves the updated player object from the {@code MessageBean} and synchronizes it
     * with the lists of active and defeated players in the game's current state.
     * If no matching player is found in either list, this indicates a potential race condition, and an
     * error is logged.
     */
    private void updatePlayer() {
        if (messageBean.getPlayer() != null) {
            Game game = viewModel.getGame();
            Player updatedPlayer = messageBean.getPlayer();
            ArrayList<Player> activePlayerList = game.getActivePlayerList();
            ArrayList<Player> defeatedPlayersList = game.getDefeatedPlayersList();
            for (Player p : activePlayerList) {
                if (p.getNickname().equals(updatedPlayer.getNickname())) {
                    activePlayerList.remove(p);
                    activePlayerList.add(updatedPlayer);

                    //This method also have to update flightBoard, because it has a reference to the player, otherwise aliasing!!
                    updateFlightRoutePlayersList(updatedPlayer);
                    return;
                }
            }
            for (Player p : defeatedPlayersList) {
                if (p.getNickname().equals(updatedPlayer.getNickname())) {
                    defeatedPlayersList.remove(p);
                    defeatedPlayersList.add(updatedPlayer);

                    //This method also have to update flightBoard, because it has a reference to the player, otherwise aliasing!!
                    updateFlightRoutePlayersList(updatedPlayer);
                    return;
                }
            }
            logger.error("Race condition detected, player not found in any list. Player nickname:", updatedPlayer.getNickname());
        }
    }


    /**
     * Updates flight route player list. This is done because {@code FlightRoute } objects have a reference
     * to every player in the game.
     */
    private void updateFlightRoutePlayersList(Player updatedPlayer) {
        Game game = viewModel.getGame();
        FlightRoute flightRoute = game.getFlightRoute();
        flightRoute.updatePlayerReference(updatedPlayer);
    }


    /**
     * Updates the game state within the ViewModel using the latest game data from the MessageBean.
     */
    private void updateAllGame() {
        if (messageBean.getGame() != null) {
            viewModel.setGame(messageBean.getGame());
        }
    }


    /**
     * Updates the player-specific data if the message receiver matches the player's nickname.
     * This method verifies that the receiver of the {@code MessageBean} is not null. If the receiver matches
     * the nickname of the player associated with the {@code PlayerView}, the method updates the player's
     * view with the latest prompt and transitions the player to the appropriate state.
     * @throws NullPointerException if the receiver in the {@code MessageBean} is null
     */
    private void singlePlayerUpdate() {
        if(messageBean.getReceiver()==null) {
            throw new NullPointerException("The receiver is null");
        }
        if (messageBean.getReceiver().equals(playerView.getNickname())) {
            updateLastArrivedPrompt();
            setPlayerState();
            return;
        }

        //If messageBean.isPromptForAll() returns true all players should receive that prompt.
        else if(messageBean.isPromptForAll()){
            updateLastArrivedPrompt();
        }
    }

    /**
     * Updates the player's view with the latest prompt received from the server.
     * This method retrieves the prompt from the {@code MessageBean} object and, if not null,
     * updates the player's view by invoking {@code setLastPromptArrivedFromServer} on the {@code PlayerView}.
     */
    private void updateLastArrivedPrompt() {
        String prompt = messageBean.getPrompt();
        if (prompt != null) {
            playerView.setLastPromptArrivedFromServer(prompt);
        }
    }

    /**
     * Updates the player's state based on the information available in the associated message bean.
     * The method retrieves the player's new state from the message bean and, if valid, transitions
     * the player's view to the corresponding state. The state transition involves creating a new
     * instance of the state using the factory method provided by {@code PlayerStateName} and updating
     * the player view with the newly instantiated state.
     */
    private void setPlayerState() {
        // Get the player state name from the message bean
        PlayerStateName playerStateName = messageBean.getPlayerStateName();
        if (playerStateName != null) {
            // Create the new state instance, nullity check of the second parameters is done by the state.
            LightPlayerState newState = playerStateName.createLightState(playerView, messageBean.getCommandRegistry());

            // Perform the view transition to the new state
            playerView.transition(newState);
        }
    }


}
