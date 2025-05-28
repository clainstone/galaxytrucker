package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

/**
 * Represents the state in which a player selects their rocket's color. This state
 * handles the player's input for choosing a rocket, validates the selection
 */
public class ChoosingRocketState extends PlayerState {

    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CH,
                "<color>(yellow|red|blue|green)",
                "choose the color of your rocket"), this::chooseRocketCommand);
    }

    @Override
    protected void automaticAction() {

    }

    /**
     * Handles the player's rocket selection process by validating the input color
     * and assigning it to the player if available. Provides appropriate feedback
     * messages depending on the success or failure of the operation.
     * @param inputCommand the command object containing details about the player's
     *                     input, including the rocket color
     */
    private void chooseRocketCommand(InputCommand inputCommand) {
        RocketColor rocketColor = null;
        try {

            //0
            rocketColor = RocketColor.valueOf(inputCommand.getAttributesList().get(0).toUpperCase());


            GameContextBean gameContextBean = game.getGameContextBean();
            synchronized (gameContextBean) {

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
                    sendMessage("You have selected a rocket");
                    handleTurn();
                } else {
                    sendErrorMessage("This rocket has already been taken, try again");
                }

            }
        } catch (IllegalArgumentException e) {
            sendErrorMessage("This rocket color does not exist, try again");
        }catch(IndexOutOfBoundsException e) {
            sendErrorMessage("Invalid rocket color");
        }


    }
}


