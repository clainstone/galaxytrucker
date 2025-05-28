package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;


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


    public ChoosingToLandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        crewToBeRemoved = getPlayer().getCrewMembersToBeRemoved();

    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CH,
                "<choose>(yes|no)",
                "now you can decide to land"), this::chooseToLandCommand);
    }

    private void chooseToLandCommand(InputCommand inputCommand) {
        getPlayer().setDecidedToLand(false);
        try {

            //0
            String attribute = inputCommand.getAttributesList().get(0);

            if (attribute.equals("yes")) {
                getPlayer().setDecidedToLand(true);
                messageBean.setPlayer(getPlayer());
                if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_SHIP_CARD_NAME)) {

                    if (getPlayer().getShip().getNumOfCrewMembers() >= crewToBeRemoved) {

                        registerEvent(LogUtils.get(EventType.DECIDED_TO_LAND, "Abandoned ship"), messageBean);

                        sendMessage(null);
                        //Sets the numbers of crew members to be removed as indicated on the top of the card.
                        getPlayer().setCrewMembersToBeRemoved(game.getAttributeExtractorVisitor().getLostCrewMembers());
                        playerFiniteStateMachine.transition(PlayerStateName.REMOVING_CREW);
                    } else {
                        getPlayer().setDecidedToLand(false);
                        registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned ship"), messageBean);
                        sendErrorMessage("You can't land because you don't have enough crew members");
                        handleTurn();
                    }
                } else if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_STATION_CARD_NAME)) {

                    registerEvent(LogUtils.get(EventType.DECIDED_TO_LAND, "Abandoned station"), messageBean);
                    //Sets the goods that can be loaded
                    getPlayer().setGoodsToLoad(game.getAttributeExtractorVisitor().getGoodsList());
                    playerFiniteStateMachine.transition(PlayerStateName.MOVING_GOODS);
                }

            } else if (attribute.equals("no")) {

                //Log the event
                if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_SHIP_CARD_NAME)) {

                    registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned ship"), messageBean);
                } else if (game.getAttributeExtractorVisitor().getName().equals(ABANDONED_STATION_CARD_NAME)) {

                    registerEvent(LogUtils.get(EventType.DECIDED_NOT_TO_LAND, "Abandoned station"), messageBean);
                }

                //No specific text is sent to the player
                sendMessage(null);
                handleTurn();
            } else {
                sendErrorMessage("Invalid attribute");
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            sendErrorMessage("Invalid attribute");
        }
    }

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

        sendMessage(null);
        handleTurn();

    }


}
