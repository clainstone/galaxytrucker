package it.polimi.ingsw.view;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**
 * The ViewModelUpdater class is responsible for synchronizing the internal game state
 * with the player's view. It's
 */
public class ViewModelUpdater {
    private static Logger logger = LogManager.getLogger(ViewModelUpdater.class);

    private PlayerView playerView;
    private ViewModel viewModel;
    private MessageBean messageBean;

    public ViewModelUpdater(PlayerView playerView, ViewModel viewModel, MessageBean messageBean) {
        this.playerView = playerView;
        this.viewModel = viewModel;
        this.messageBean = messageBean;
    }

    public void update() {
        synchronized (viewModel) {
            updateAllGame();
            updatePlayer();


            singlePlayerUpdate();
        }
    }

    //Le posizioni dei player devono essere inserite nella flightRoute non nel player, rischio confusione
    //Infatti quando faccio un update della flightRoute dovrei inviare al client anche il player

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
                    return;
                }
            }
            for (Player p : defeatedPlayersList) {
                if (p.getNickname().equals(updatedPlayer.getNickname())) {
                    defeatedPlayersList.remove(p);
                    defeatedPlayersList.add(updatedPlayer);
                    return;
                }
            }
            logger.error("Race condition detected: Player not found in any list. Player nickname: {}", updatedPlayer.getNickname());


        }
    }


    private void updateAllGame() {
        if (messageBean.getGame() != null) {
            viewModel.setGame(messageBean.getGame());
        }
    }


    private void singlePlayerUpdate() {
        if (messageBean.getReceiver().equals(playerView.getNickname())) {
            updateLastArrivedPrompt();
            setPlayerState();
        }
    }


    private void updateLastArrivedPrompt() {
        String prompt = messageBean.getPrompt();
        if (prompt != null) {
            playerView.setLastPromptArrivedFromServer(prompt);
        }
    }

    private void setPlayerState() {

        // Get the player state name from the message bean
        PlayerStateName playerStateName = messageBean.getPlayerStateName();
        if (playerStateName != null) {
            // Create the new state instance
            LightPlayerState newState = playerStateName.createState(playerView, messageBean.getCommandRegistry());

            // Perform the view transition to the new state
            playerView.transition(newState);
        }
    }


}
