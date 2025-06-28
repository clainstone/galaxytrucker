package it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.HashMap;

/**
 * The ChoosingPlanetState class represents a state within the PlayerFiniteStateMachine in which
 * the player is selecting a planet to land on.
 * This state provides the option to either select a planet for landing or stop the selection process.
 */
public class ChoosingPlanetState extends PlayerState {
    /**
     * Class constructor that also checks if the player is online.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     *
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     *
     */
    public ChoosingPlanetState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();

    }

    /**
     * initializes the connections command and the early land command, then the CH (ChoosePlanetCommand) and the STOP (StopChoosingPlanetCommand).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHOOSE, "<index>", "choose a planet"), this::choosePlanetCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP, "", "stop choosing"), this::stopChoosingPlanetCommand);
    }

    /**
     * executes the StopChoosingPlanet command after a delay of 2 seconds.
     * it happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        //Automatically decides not to land
        longWait();

        stopChoosingPlanetCommand(null);
    }

    /**
     * Handles the choose planet command by allowing the player to select a planet to land on,
     * validating the input, and transitioning the player's state accordingly.
     *
     * @param inputCommand the input command object
     */
    private void choosePlanetCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        GameContextBean mementoBean = game.getGameContextBean().clone();

        try {

            //0
            int indexExt = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //Conversion from 1-based to 0-based
            int index = indexExt - 1;

            GameContextBean gameContextBean = game.getGameContextBean();
            HashMap<Integer, Planet> planetMap = gameContextBean.getRemainingPlanet();
            if (planetMap.containsKey(index) && planetMap.get(index) != null) {
                getPlayer().setChosenPlanet(planetMap.get(index));
                getPlayer().setGoodsToLoad(planetMap.get(index).getGoodsList());
                planetMap.put(index, null);
                messageBean.setPlayer(getPlayer());
                messageBean.setGameContextBean(gameContextBean);
                registerEvent(LogUtils.get(EventType.LANDED_ON_PLANET, indexExt), messageBean);
                sendMessage(null,true);
                handleTurn();
            } else {
                game.setGameContextBean(mementoBean);
                game.setPlayer(mementoPlayer);
                sendErrorMessage("You can't land on that planet");
            }

        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setGameContextBean(mementoBean);
            game.setPlayer(mementoPlayer);
            sendErrorMessage("Invalid attributes");
        }

    }

    /**
     * Stops the process of selecting a planet to land on and transitions to the next phase
     * of the player's turn.
     *
     * @param inputCommand the input command object
     */
    private void stopChoosingPlanetCommand(InputCommand inputCommand) {
        registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "a planet"), messageBean);
        sendMessage(null,true);
        handleTurn();
    }


}
