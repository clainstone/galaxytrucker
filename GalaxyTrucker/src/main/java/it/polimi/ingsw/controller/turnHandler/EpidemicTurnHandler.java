package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Handles turn during Epidemic Card
 */
public class EpidemicTurnHandler extends TurnHandler {
    private int choosingPlayers;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public EpidemicTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * adds one more to the registeredPlayers, if the registeredPlayers is equal to the ChoosingPlayers the {@link #coreFunction()} is executed.
     */
    @Override
    protected void handle() {
        registeredPlayers++;
        if (registeredPlayers == choosingPlayers) {
            coreFunction();
        }
    }

    /**
     * for each active player gets a list of connectedCabins non-empty and sets the player State to {@link PlayerStateName#REMOVING_CREW_EPIDEMIC}-
     * if there are no connectedCabins non-empty a message is sent to the player.
     */
    @Override
    public void start() {
        MessageBean messageBean1 = new MessageBean();
        registeredPlayers = 0;
        choosingPlayers = 0;
        for (Player player : game.getActivePlayerList()) {

            //Retrieves for every player the non-empty cabins that are directly connected to another cabin.
            ArrayList<Cabin> connectedCabins = player.getShip().getCommunicatingCabins()
                    .stream().filter((el) -> !el.isEmpty()).collect(Collectors.toCollection(ArrayList::new));

            if (!connectedCabins.isEmpty()) {

                //If the player got at minimum 2 cabins connected
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove crew members to adjacent cabins"), messageBean1, player.getNickname());
                send(messageBean1);
                choosingPlayers++;
                gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.REMOVING_CREW_EPIDEMIC);
            } else {

                //If the player doesn't have any cabins connected.
                MessageBean messageBean = new MessageBean(player.getNickname());
                registerEvent(LogUtils.get(EventType.NO_CONNECTED_CABINS), messageBean, player.getNickname());
                send(messageBean);
            }
        }

        //If no one got connected cabins, the processing of this card ends.
        if (choosingPlayers == 0) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Epidemic"), messageBean);
            send(messageBean);
            coreFunction();
        }
    }
}
