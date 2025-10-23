package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;


/**
 * Represents the state where the player is deciding whether to land on an Abandoned Ship or Abandoned Station.
 * This state allows the player to choose 'yes' or 'no' to landing.
 * Depending on the choice and the specific card encountered (Abandoned Ship or Station),
 * the game will transition to a subsequent state (removing crew or moving goods)
 * or proceed with the turn if the player chooses not to land.
 */
public class ChoosingToLandState extends PlayerState {
    private final String ABANDONED_SHIP_CARD_NAME = "ABANDONED_SHIP_CARD";
    private final String ABANDONED_STATION_CARD_NAME = "ABANDONED_STATION_CARD";

    private int crewToBeRemoved;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also sets the number of crewMember to be removed and checks if the player is online.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     * <p>
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     *                                 to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     */
    public ChoosingToLandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        crewToBeRemoved = getPlayer().getCrewMembersToBeRemoved();
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();

    }

    /**
     * Processes the decision to land on an abandoned ship or station based on the player's input.
     * The method evaluates the player's ability to land base on the crewTobeRemoved
     * if enough the player can decide whether to land or not
     *
     * @param inputCommand the input command provided by the player
     */
    private void chooseToLandCommand(InputCommand inputCommand) {
        getPlayer().setDecidedToLand(false);
        try {

            //0
            String attribute = inputCommand.getAttributesList().get(0);

            if (attribute.equals("yes")) {

                messageBean.setPlayer(getPlayer());
                if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_SHIP_CARD_NAME)) {

                    if (getPlayer().getShip().getNumOfCrewMembers() >= crewToBeRemoved) {
                        logger.debug(crewToBeRemoved + " crew members to be removed");
                        //Enough crew members to be removed as a penalty
                        getPlayer().setDecidedToLand(true);
                        registerEvent(LogUtils.get(EventType.DECIDED_TO_LAND, "Abandoned ship"), messageBean);

                        sendMessage(null, true);

                        //Sets the numbers of crew members to be removed as indicated on the top of the card.
                        getPlayer().setCrewMembersToBeRemoved(game.getAttributeExtractorVisitor().getLostCrewMembers());
                        playerFiniteStateMachine.transition(PlayerStateName.REMOVING_CREW);
                    } else {

                        //Not enough crew members to be removed.
                        getPlayer().setDecidedToLand(false);
                        registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned ship"), messageBean);
                        sendErrorMessage("You can't land because you don't have enough crew members", true);
                        handleTurn();
                    }
                } else if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_STATION_CARD_NAME)) {

                    //Required crew members to land on the abandoned station
                    int requiredCrewMembers = game.getAttributeExtractorVisitor().getRequiredCrewMembers();
                    if (getPlayer().getShip().getNumOfCrewMembers() >= requiredCrewMembers) {

                        //If the player has enough crew members to land on the station, he can land.
                        getPlayer().setDecidedToLand(true);
                        registerEvent(LogUtils.get(EventType.DECIDED_TO_LAND, "Abandoned station"), messageBean);
                        //Sets goods that can be loaded
                        getPlayer().setGoodsToLoad(game.getAttributeExtractorVisitor().getGoodsList());
                        logger.debug("GOODS TO LOAD : " + game.getAttributeExtractorVisitor().getGoodsList().size());
                        sendMessage(null, true);
                        playerFiniteStateMachine.transition(PlayerStateName.MOVING_GOODS);
                    } else {

                        //If the player doesn't have enough crew members to land on the station, he can't land.
                        getPlayer().setDecidedToLand(false);
                        registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned ship"), messageBean);
                        sendErrorMessage("You can't land because you don't have enough crew members", true);
                        handleTurn();
                    }

                }

            } else if (attribute.equals("no")) {

                //The player explicitly decided not to land on the abandoned ship or station.
                getPlayer().setDecidedToLand(false);

                //Log the event
                if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_SHIP_CARD_NAME)) {
                    registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned ship"), messageBean);
                } else if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_STATION_CARD_NAME)) {
                    registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned station"), messageBean);
                }
                sendMessage(null, true);
                handleTurn();
            } else {
                sendErrorMessage("Invalid attribute", false);
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            sendErrorMessage("Invalid attribute", false);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes default PlayerState's Command (connections command and early land command) and the CH command (ChooseToLand Command) is added.
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHOOSE,
                "<choose>(yes|no)",
                "decide to land"), this::chooseToLandCommand);
    }

    /**
     * The system automatically decides that the disconnected player should not land on the abandoned ship or station.
     * Happens only if the player is disconnected or crash.
     * the Player's state is then set to WaitState.
     */
    @Override
    protected void automaticAction() {
        longWait();

        //Log the event
        if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_SHIP_CARD_NAME)) {
            registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned ship"), messageBean);
        } else if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_STATION_CARD_NAME)) {
            registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned station"), messageBean);
        }

        getPlayer().setDecidedToLand(false);

        sendMessage(null, true);
        handleTurn();
    }


}
