package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

/**
 * Represents the state in which a player selects their rocket's color. This state
 * handles the player's input for choosing a rocket, validates the selection
 */
public class ChoosingRocketState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Handles the player's rocket selection process by validating the input color
     * and assigning it to the player if available.
     * if the rocket color is not available an error message is then sent to the player
     *
     * @param inputCommand the command object containing details about the player's
     *                     input, including the rocket color
     */
    public void chooseRocketCommand(InputCommand inputCommand) {
        RocketColor rocketColor = null;
        Player mementoPlayer = getPlayer().clone();
        GameContextBean mementoBean = game.getGameContextBean().clone();
        try {

            //0
            rocketColor = RocketColor.valueOf(inputCommand.getAttributesList().get(0).toUpperCase());


            GameContextBean gameContextBean = game.getGameContextBean();

            //Queries the gameContextBean to see if the rocket color is available
            if (gameContextBean.getRemainingRocketColor().contains(rocketColor)) {

                //If the color is available, remove it from the list of remaining colors and assign it to the player
                gameContextBean.getRemainingRocketColor().remove(rocketColor);
                messageBean.setGameContextBean(gameContextBean);

                //Sets the rocket color in Player class
                Player player = getPlayer();
                player.setRocketColor(rocketColor);

                //Assign the corresponding cabin, given the rocket color chosen
                ShipComponent starterCabin = game.getFlightBoard().removeAndGetStarterCabin(rocketColor);

                //Adds that cabin to the center of the ship.
                getPlayer().getShip().addComponentToCenter(starterCabin);

                messageBean.setPlayer(player);

                //Registers the event of choosing the rocket color
                registerEvent(LogUtils.get(EventType.SELECT_ROCKET_COLOR, rocketColor.toString()), messageBean);
                sendMessage(null, true);
                handleTurn();
            } else {
                game.setGameContextBean(mementoBean);
                game.setPlayer(mementoPlayer);
                sendErrorMessage("This rocket has already been taken, try again", false);
            }


        } catch (IllegalArgumentException e) {
            game.setGameContextBean(mementoBean);
            game.setPlayer(mementoPlayer);
            sendErrorMessage("This rocket color does not exist, try again", false);
        } catch (IndexOutOfBoundsException e) {
            game.setGameContextBean(mementoBean);
            game.setPlayer(mementoPlayer);
            sendErrorMessage("Invalid rocket color", false);
        }


    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection commands and early land, the command CH is then added.
     * CH command is used to choose the color fo the rocket
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHOOSE,
                "<color>(blue|red|yellow|green)",
                "choose the color"), this::chooseRocketCommand);
    }

    /**
     * Selects the first rocket color that is free and assigns it to the player.
     * <p>
     * this happens only if the player is disconnected or crashed, the reconnected player
     * gets the first available color and its State is then changed to the Wait State
     */
    @Override
    protected void automaticAction() {


        ArrayList<RocketColor> remainingRocketColor = game.getGameContextBean().getRemainingRocketColor();
        if (!remainingRocketColor.isEmpty()) {

            //Chooses the first rocket color that is free
            RocketColor rocketColor = remainingRocketColor.get(0);

            remainingRocketColor.remove(rocketColor);
            messageBean.setGameContextBean(game.getGameContextBean());

            //Sets the rocket color in Player class
            Player player = getPlayer();
            player.setRocketColor(rocketColor);

            //Assign the corresponding cabin, given the rocket color chosen
            ShipComponent starterCabin = game.getFlightBoard().removeAndGetStarterCabin(rocketColor);

            //Adds that cabin to the center of the ship.
            getPlayer().getShip().addComponentToCenter(starterCabin);

            messageBean.setPlayer(player);
            //Registers the event of choosing the rocket color
            registerEvent(LogUtils.get(EventType.SELECT_ROCKET_COLOR, rocketColor.toString()), messageBean);
            sendMessage(null, true);
            handleTurn();
        } else {
            logger.error("No remaining rocket color");
            throw new RuntimeException("No remaining rocket color");
        }


    }
}


