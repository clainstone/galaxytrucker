package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.turnHandler.CombatZoneTurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Size;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.Message;

import java.util.ArrayList;

public class PiratesCardTurnHandler extends TurnHandler {
    private int shotIndex;
    private ArrayList<CannonFire> shotList;

    private int gainedCredits;
    private int requiredCannonStrength;

    private ArrayList<Player> losers;

    private Player playerInTurn;
    private PiratesCardPhase piratesCardPhase;

    private int lostDays;

    private int activatingPlayers;

    private int registeredPlayers;


    private static final Logger logger = LogManager.getLogger(PiratesCardTurnHandler.class);

    public PiratesCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        switch (piratesCardPhase) {
            case ATTACKING -> computeFirePower();
            case FIRING -> {
                registeredPlayers++;
                if (registeredPlayers == activatingPlayers) {
                    handleFiringPhase();
                }
            }
        }
    }

    @Override
    public void start() {
        piratesCardPhase = PiratesCardPhase.ATTACKING;
        shotIndex = -1;
        losers = new ArrayList<>();
        activatingPlayers = 0;
        registeredPlayers = 0;
        shotList = game.getAttributeExtractorVisitor().getShotsList();
        lostDays = game.getAttributeExtractorVisitor().getLostDays();
        gainedCredits = game.getAttributeExtractorVisitor().getCredits();
        requiredCannonStrength = game.getAttributeExtractorVisitor().getRequireCannonStrength();

        String firstPlayer = game.getFlightRoute().getFirstPlayer();
        playerInTurn = game.getPlayerByNickname(firstPlayer);

        handleCannonActivationPhase();

    }

    private void computeFirePower() {
        double firePower = playerInTurn.getShip().calculateFirePower();
        if (firePower > requiredCannonStrength) {
            //WON
            playerInTurn.addCredits(gainedCredits);
            game.getFlightRoute().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPlayer(playerInTurn);
            messageBean.setPrompt("You gained " + gainedCredits + " credits, but you lost " + lostDays + " days");
            send(messageBean);

            handleFiringPhase();
        } else if (firePower == requiredCannonStrength) {
            //DRAW
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setPrompt("You draw, the enemies has not been killed");
            send(messageBean);

            handleCannonActivationPhase();
        } else {
            losers.add(playerInTurn);
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setPrompt("You have lost against this enemy");
            send(messageBean);

            handleCannonActivationPhase();
        }
    }


    private void handleCannonActivationPhase() {
        String nextPlayer = "";
        if (playerInTurn == null) {
            String firstPlayer = game.getFlightRoute().getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(firstPlayer);
        } else {
            nextPlayer = game.getFlightRoute().getNextPlayer(playerInTurn.getNickname());
            if (nextPlayer != null) playerInTurn = game.getPlayerByNickname(nextPlayer);
        }
        if (nextPlayer != null) {
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
            return;
        } else {
            piratesCardPhase = PiratesCardPhase.FIRING;
            handleFiringPhase();
        }
    }

    private void handleFiringPhase() {
        registeredPlayers = 0;
        activatingPlayers = 0;
        if (losers.isEmpty()) {
            MessageBean messageBean = new MessageBean();
            messageBean.setPrompt("No one has been defeated");
            send(messageBean);

            coreFunction();
        } else {
            shotIndex++;
            if (shotIndex >= shotList.size()) {
                MessageBean messageBean = new MessageBean();
                messageBean.setPrompt("All shots have been fired");
                send(messageBean);

                coreFunction();
            } else {
                rollDice(losers.getFirst());
                for (Player player : losers) {
                    applyShotPenalty(player);
                }
                if (activatingPlayers == 0) handleFiringPhase();
            }
        }

    }

    private void applyShotPenalty(Player player) {

        int result = game.getFlightBoard().getDice().getCurrValue();

        int coordinate = 0;

        //Gets the shots
        CannonFire currentCannonFire = shotList.get(shotIndex);

        //Gets the direction of the shot
        Direction direction = currentCannonFire.getDirection();

        //Need to convert the result of the dice(a coordinate x or y, depending on shot's direction)
        if (direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM)) coordinate = xConverter(result);
        else if (direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT))
            coordinate = yConverter(result);

        //Retrieves if the ship is hit
        Coordinates coordinates = player.getShip().isHitShot(direction, coordinate);
        if (coordinates != null) {

            //If the shot is big, the component is always destroyed
            if (currentCannonFire.getSize().equals(Size.BIG)) {
                try {

                    //Unsolder the component, so it can be removed
                    ShipComponent destroyed = player.getShip().getComponentAt(coordinates);
                    destroyed.setIsSoldered(false);

                    //Removes the component at that coordinate
                    player.getShip().removeComponentAt(coordinates);

                    //Adds the removed component to the ship discard
                    player.getShip().getShipdiscart().addComponent(destroyed);

                    //Updates the player
                    MessageBean messageBean = new MessageBean(player.getNickname());
                    messageBean.setPlayer(player);
                    messageBean.setPrompt("You lost a component at" + coordinates);
                    send(messageBean);

                    if (player.getShip().checkFragmentation()) {
                        activatingPlayers++;
                        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.FLYING_SHIP_FIX);
                    }
                } catch (EmptyCoordinatesException | InvalidIndexException | SolderedComponentException e) {
                    //Catch clause should be impossible due to checks that has been done before
                    logger.error("Invalid behaviour");
                }
            } else {
                //Saves in Player class info about the shots, so they can be retrieved by the corresponding player state
                player.setShotsDirection(direction);
                player.setShotsCoordinate(coordinate);

                activatingPlayers++;
                //Transitions to the state where he can activate shields
                gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ACTIVATING_SHIELDS);
            }
        } else {
            //The player is safe because the shot missed his ship
            MessageBean messageBean = new MessageBean(player.getNickname());
            messageBean.setPrompt("Shots from the" + direction + "missed your ship");
            send(messageBean);
        }
    }


    enum PiratesCardPhase {
        ATTACKING,
        FIRING
    }
}
