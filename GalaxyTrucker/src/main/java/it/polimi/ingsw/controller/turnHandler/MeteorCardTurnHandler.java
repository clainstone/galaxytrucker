package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Meteor;
import it.polimi.ingsw.model.Card.Size;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class MeteorCardTurnHandler extends TurnHandler {
    private ArrayList<Meteor> meteorList;
    private int meteorIndex;
    private Player playerInTurn;

    private static final Logger logger = LogManager.getLogger(MeteorCardTurnHandler.class);


    private int playersActivating;

    public MeteorCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        meteorList = new ArrayList<>();
        meteorIndex = 0;
        playersActivating = 0;
        registeredPlayers=0;
    }

    @Override
    protected void handle() {
        registeredPlayers++;
        if(registeredPlayers==playersActivating) {
            meteorIndex++;
            meteorCardLogic();
        }
    }

    @Override
    public void start() {
        meteorList = game.getAttributeExtractorVisitor().getMeteorList();
        meteorCardLogic();
    }

    private void meteorCardLogic() {
        registeredPlayers=0;
        playersActivating=0;
        if (meteorIndex >= meteorList.size()) {
            coreFunction();
        } else {
            String playerInTurnNick = game.getFlightRoute().getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(playerInTurnNick);
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ROLL_DICE);
            rollDice(playerInTurn);
            int result = game.getFlightBoard().getDice().getCurrValue();
            Meteor meteor = meteorList.get(meteorIndex);
            int coordinate = 0;
            Direction direction = meteor.getMeteorDirection();

            if (direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM)) coordinate = xConverter(result);
            else if (direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT))
                coordinate = yConverter(result);

            for (Player player : game.getActivePlayerList()) {
                Coordinates coordinates = player.getShip().isHitShot(direction, coordinate);

                //The ship has been hit
                if(coordinates!=null){
                    try {
                        ShipComponent shipComponent = player.getShip().getComponentAt(coordinates);
                        if (meteor.getMeteorSize().equals(Size.SMALL)) {
                            if(direction.equals(Direction.LEFT) && shipComponent.getWest().isConnector() ||
                                    direction.equals(Direction.BOTTOM) && shipComponent.getSouth().isConnector() ||
                                    direction.equals(Direction.RIGHT) && shipComponent.getEast().isConnector() ||
                                    direction.equals(Direction.TOP) && shipComponent.getNorth().isConnector()){
                                playersActivating++;
                                player.setShotsCoordinate(coordinate);
                                player.setShotsDirection(direction);
                                gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ACTIVATING_SHIELDS);
                            }
                            else{
                                MessageBean messageBean = new MessageBean(player);
                                messageBean.setPrompt("Your ship survived at this shot");
                                send(messageBean);
                            }
                        }
                        else{
                            playersActivating++;
                            player.setShotsCoordinate(coordinate);
                            player.setShotsDirection(direction);
                            gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ACTIVATING_CANNONS);
                        }
                    } catch (EmptyCoordinatesException | InvalidIndexException e) {
                       logger.error("Invalid behaviour");
                    }

                }
            }
            if(playersActivating==0) {
                registeredPlayers=-1;
                handle();
            }
        }
    }


}
