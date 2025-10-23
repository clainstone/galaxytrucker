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
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**
 * Handle turns during the meteor card activation,
 */
public class MeteorCardTurnHandler extends TurnHandler {
    private static final Logger logger = LogManager.getLogger(MeteorCardTurnHandler.class);
    private ArrayList<Meteor> meteorList;
    private int meteorIndex;
    private Player playerInTurn;
    private int playersActivating;
    private boolean diceNeedToBeRolled;
    private boolean diceJustRolled;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public MeteorCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        meteorList = new ArrayList<>();
        meteorIndex = 0;
        playersActivating = 0;
        registeredPlayers = 0;
        diceNeedToBeRolled = true;
        diceJustRolled = false;
    }

    /**
     * Handles the complete logic of processing a meteor card during the game.
     * This method coordinates the actions taken when a meteor card is activated,
     * including processing meteor direction, determining hits on player ships,
     * and managing player responses such as activating shields or cannons.
     */
    private void meteorCardLogic() {
        registeredPlayers = 0;
        playersActivating = 0;

        //If the current meteor was the last one
        if (meteorIndex >= meteorList.size()) {

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Meteor"), messageBean);
            send(messageBean);

            coreFunction();
        } else {
            if (diceNeedToBeRolled) {
                String playerInTurnNick = getFirstPlayer();
                playerInTurn = game.getPlayerByNickname(playerInTurnNick);
                diceNeedToBeRolled = false;
                diceJustRolled = true;
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ROLL_DICE);
                rollDice(playerInTurn);
                return;
            } else {
                diceJustRolled = false;
                int result = game.getFlightBoard().getDiceValue();
                Meteor meteor = meteorList.get(meteorIndex);

                MessageBean messageBean1 = new MessageBean();
                registerEvent(LogUtils.get(EventType.CURRENT_METEOR, meteor.toString(), meteorIndex + 1), messageBean1);
                send(messageBean1);

                int coordinate = 0;
                Direction direction = meteor.getMeteorDirection();

                //Need to convert the result of the dice in a coordinate x or y, depending on the meteor's direction.
                if (direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM))
                    coordinate = xConverter(result);
                else if (direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT))
                    coordinate = yConverter(result);

                //For every player checks whether the ship has been hit by the meteor.
                for (Player player : game.getActivePlayerList()) {
                    Coordinates coordinates = player.getShip().isHitShot(direction, coordinate);

                    //The ship has been hit
                    if (coordinates != null) {
                        MessageBean messageBean2 = new MessageBean();
                        registerEvent(LogUtils.get(EventType.BEEN_HIT, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean2, player.getNickname());
                        send(messageBean2);

                        try {
                            ShipComponent shipComponent = player.getShip().getComponentAt(coordinates);

                            //Small meteor logic
                            if (meteor.getMeteorSize().equals(Size.SMALL)) {

                                //If the small meteor is hitting an exposed connector
                                if (direction.equals(Direction.LEFT) && shipComponent.getWest().isConnector() || direction.equals(Direction.BOTTOM) && shipComponent.getSouth().isConnector() || direction.equals(Direction.RIGHT) && shipComponent.getEast().isConnector() || direction.equals(Direction.TOP) && shipComponent.getNorth().isConnector()) {

                                    MessageBean messageBean3 = new MessageBean();
                                    registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate shields"), messageBean3, player.getNickname());
                                    send(messageBean3);

                                    //Increases the number of player that are activating something(cannon or shield)
                                    playersActivating++;
                                    player.setShotsCoordinate(coordinate);
                                    player.setShotsDirection(direction);
                                    gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ACTIVATING_SHIELDS);
                                } else {
                                    MessageBean messageBean5 = new MessageBean(player);
                                    registerEvent(LogUtils.get(EventType.SURVIVED_TO_SHOT, "that side was not an exposed connector"), messageBean5, player.getNickname());
                                    send(messageBean5);
                                }
                            }
                            //Big meteor logic
                            else {

                                MessageBean messageBean4 = new MessageBean();
                                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate cannons"), messageBean4, player.getNickname());
                                send(messageBean4);

                                //Increases the number of player that are activating something(cannon or shield)
                                playersActivating++;
                                player.setShotsCoordinate(coordinate);
                                player.setShotsDirection(direction);
                                gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.METEOR_ACTIVATING_CANNONS);
                            }
                        } catch (EmptyCoordinatesException | InvalidIndexException e) {
                            logger.error("Invalid behaviour");
                            throw new RuntimeException(e);
                        }

                    } else {

                        //The ship of the player has been missed by the meteor
                        MessageBean messageBean5 = new MessageBean();
                        registerEvent(LogUtils.get(EventType.BEEN_MISSED, "meteor"), messageBean5, player.getNickname());
                        send(messageBean5);
                    }
                }
            }

            //If no one has been hit
            if (playersActivating == 0) {
                meteorIndex++;
                diceNeedToBeRolled = true;
                meteorCardLogic();
            }
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * updates local references then if the dice is already rolled the meteorological is started, if not a new registered players is added and if
     * registered player is also an activating player the MeteorCard logic is also started. {@link #meteorCardLogic()}
     */
    @Override
    protected void handle() {
        //Updates local references
        if (playerInTurn != null) playerInTurn = updatePlayer(playerInTurn);
        if (diceJustRolled) meteorCardLogic();
        else {
            registeredPlayers++;
            if (registeredPlayers == playersActivating) {
                diceNeedToBeRolled = true;
                meteorIndex++;
                meteorCardLogic();
            }
        }
    }

    /**
     * sets the metorList and then executes the card logic.
     */
    @Override
    public void start() {

        meteorList = game.getAttributeExtractorVisitor().getMeteorList();
        meteorCardLogic();
    }


}
