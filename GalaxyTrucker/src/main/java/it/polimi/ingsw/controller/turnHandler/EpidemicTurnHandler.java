package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Cabin;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class EpidemicTurnHandler extends TurnHandler {
    private int choosingPlayers;


    public EpidemicTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        registeredPlayers++;
        if(registeredPlayers==choosingPlayers){
            coreFunction();
        }
    }

    @Override
    public void start() {
        registeredPlayers = 0;
        choosingPlayers = 0;
        for(Player player : game.getActivePlayerList()){
           ArrayList<Cabin> connectedCabins=player.getShip().getCommunicatingCabins()
                   .stream().filter((el)->!el.isEmpty()).collect(Collectors.toCollection(ArrayList::new));

           if(!connectedCabins.isEmpty()){
               choosingPlayers++;
               gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.REMOVING_CREW_EPIDEMIC);
           }
           else{
               MessageBean messageBean = new MessageBean(player.getNickname());
               messageBean.setPrompt("You don't have non empty connected cabins");
               send(messageBean);
           }
        }
        if(choosingPlayers == 0){
            coreFunction();
        }
    }
}
