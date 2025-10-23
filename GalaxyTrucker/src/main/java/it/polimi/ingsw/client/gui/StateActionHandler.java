package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.client.gui.panes.ship.ButtonType;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Card.Direction;
import javafx.beans.value.ChangeListener;

import java.util.HashMap;

/**
 * The StateActionHandler class is responsible for managing and handling state-based actions in the application. It
 * provides methods and mechanisms to execute specific actions when entering or exiting various player states. This
 * class follows a singleton pattern to ensure a single instance is used across the application.
 * The primary purpose of this class is to:
 * - Map specific actions to be executed on entering and exiting states.
 * - Listen and react to changes in the player's state.
 */
public class StateActionHandler {

    private static StateActionHandler instance;
    private final HashMap<PlayerStateName, Runnable> onStateEnterActions;
    private final HashMap<PlayerStateName, Runnable> onStateExitActions;
    private final ChangeListener<PlayerStateName> stateNameChangeListener;

/*================================CONSTRUCTORS AREA==================================*/
    private StateActionHandler() {
        onStateEnterActions = new HashMap<>();
        onStateExitActions = new HashMap<>();
        mapStateEnterActions();
        mapOnStateExitActions();
        stateNameChangeListener = (obs, oldVal, newVal) -> {
            if (newVal != null && newVal != oldVal) {
                executeOnExitAction(oldVal);
                executeOnEnterAction(newVal);
            }
        };
        GUIClientController.getInstance().getCurrentState().addListener(stateNameChangeListener);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void dispose() {
        GUIClientController.getInstance().getCurrentState().removeListener(stateNameChangeListener);
    }

/*================================GETTERS AREA==================================*/
    public static StateActionHandler getInstance() {
        if (instance == null)
            instance = new StateActionHandler();
        return instance;
    }

    private void executeOnEnterAction(PlayerStateName playerStateName) {
        if (onStateEnterActions.get(playerStateName) != null) {
            onStateEnterActions.get(playerStateName).run();
        }
    }

    private void executeOnExitAction(PlayerStateName playerStateName) {
        if (onStateExitActions.get(playerStateName) != null) {
            onStateExitActions.get(playerStateName).run();
        }
    }


    private void mapStateEnterActions() {
        onStateEnterActions.put(PlayerStateName.PLACING_ROCKET, this::placingRocketEnter);
        onStateEnterActions.put(PlayerStateName.EMPTY_HAND, this::emptyHandEnter);
        onStateEnterActions.put(PlayerStateName.CHECK_SHIP, this::checkShipEnter);
        onStateEnterActions.put(PlayerStateName.BUILDING_SHIP_FIX, this::buildingShipFixEnter);
        onStateEnterActions.put(PlayerStateName.POPULATING_SHIP, this::populatingShipEnter);
        onStateEnterActions.put(PlayerStateName.CHOOSING_PLANET, this::choosingPlanetEnter);
        onStateEnterActions.put(PlayerStateName.MOVING_GOODS, this::movingGoodsEnter);
        onStateEnterActions.put(PlayerStateName.ACTIVATING_CANNONS, this::activatingEnter);
        onStateEnterActions.put(PlayerStateName.METEOR_ACTIVATING_CANNONS, this::activatingEnter);
        onStateEnterActions.put(PlayerStateName.ACTIVATING_ENGINES, this::activatingEnter);
        onStateEnterActions.put(PlayerStateName.ACTIVATING_SHIELDS, this::activatingEnter);
        onStateEnterActions.put(PlayerStateName.ACCEPTING_REWARD, this::acceptingEnter);
        onStateEnterActions.put(PlayerStateName.CHOOSING_TO_LAND, this::acceptingEnter);
        onStateEnterActions.put(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS, this::calculatingExposedConnectorsEnter);
        onStateEnterActions.put(PlayerStateName.FLYING_SHIP_FIX, this::flyingShipFixEnter);
        onStateEnterActions.put(PlayerStateName.REMOVING_BATTERIES, this::removingBatteriesEnter);
        onStateEnterActions.put(PlayerStateName.REMOVING_CREW, this::removingCrewEnter);
        onStateEnterActions.put(PlayerStateName.REMOVING_CREW_EPIDEMIC, this::removingCrewEnter);
        onStateEnterActions.put(PlayerStateName.REMOVING_GOODS, this::removingGoodsEnter);
        onStateEnterActions.put(PlayerStateName.ROLL_DICE, this::rollDiceEnter);
        onStateEnterActions.put(PlayerStateName.TURN_CARD, this::drawCardEnter);
        onStateEnterActions.put(PlayerStateName.END, this::endEnter);


    }

    private void mapOnStateExitActions() {
        onStateExitActions.put(PlayerStateName.START, this::startStateExit);
        onStateExitActions.put(PlayerStateName.BUILDING_SHIP_FIX, this::buildingShipFixExit);
        onStateExitActions.put(PlayerStateName.POPULATING_SHIP, this::populatingShipExit);
        onStateExitActions.put(PlayerStateName.CHOOSING_PLANET, this::choosingPlanetExit);
        onStateExitActions.put(PlayerStateName.MOVING_GOODS, this::movingGoodsExit);
        onStateExitActions.put(PlayerStateName.ACTIVATING_CANNONS, this::activatingExit);
        onStateExitActions.put(PlayerStateName.METEOR_ACTIVATING_CANNONS, this::activatingExit);
        onStateExitActions.put(PlayerStateName.ACTIVATING_ENGINES, this::activatingExit);
        onStateExitActions.put(PlayerStateName.ACTIVATING_SHIELDS, this::activatingExit);
        onStateExitActions.put(PlayerStateName.ACCEPTING_REWARD, this::acceptingExit);
        onStateExitActions.put(PlayerStateName.CHOOSING_TO_LAND, this::acceptingExit);
        onStateExitActions.put(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS, this::calculatingExposedConnectorsExit);
        onStateExitActions.put(PlayerStateName.FLYING_SHIP_FIX, this::flyingShipFixExit);
        onStateExitActions.put(PlayerStateName.REMOVING_BATTERIES, this::removingBatteriesExit);
        onStateExitActions.put(PlayerStateName.REMOVING_CREW, this::removingCrewExit);
        onStateExitActions.put(PlayerStateName.REMOVING_CREW_EPIDEMIC, this::removingCrewExit);
        onStateExitActions.put(PlayerStateName.REMOVING_GOODS, this::removingGoodsExit);
        onStateExitActions.put(PlayerStateName.ROLL_DICE, this::rollDiceExit);
    }


    //=============ENTER STATE ACTIONS==================

    private void emptyHandEnter() {
        StageManager.getInstance().activateRocketPositionSelection();
        StageManager.getInstance().showShipButton(ButtonType.DEBUG);
    }

    private void placingRocketEnter() {
        StageManager.getInstance().hideSmallDecks();
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().removeHeapPanesClickActions();
        StageManager.getInstance().showStage(StageNames.FLIGHT_BOARD_STAGE, Direction.BOTTOM);
    }

    private void checkShipEnter() {
        StageManager.getInstance().deactivateRocketPositionSelection();
        StageManager.getInstance().hideSmallDecks();
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().removeHeapPanesClickActions();
        StageManager.getInstance().showShipButton(ButtonType.CHECK_SHIP);
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
    }

    private void buildingShipFixEnter() {
        StageManager.getInstance().activateDeleteClickActions();
    }

    private void populatingShipEnter() {
        StageManager.getInstance().hideShipButtons();
        StageManager.getInstance().showCrewBottomBar();
        StageManager.getInstance().activateShipPopulateActions();
        StageManager.getInstance().showShipButton(ButtonType.STOP);
    }

    private void choosingPlanetEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().showShipButton(ButtonType.STOP);
        StageManager.getInstance().showPlanetBottomBar();
    }

    private void movingGoodsEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().showShipButton(ButtonType.STOP);
        StageManager.getInstance().showGoodsToLoad();
    }

    private void activatingEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().showShipButton(ButtonType.STOP);
        StageManager.getInstance().activateActivateActions();
    }

    private void acceptingEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().hideShipButtons();
        StageManager.getInstance().showChoiceButtons();
    }

    private void calculatingExposedConnectorsEnter() {
        StageManager.getInstance().hideShipButtons();
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().showShipButton(ButtonType.CALCULATE);
    }

    private void flyingShipFixEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().activateChooseClickActions();
    }

    private void removingBatteriesEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().activateDeleteClickActions();
    }

    private void removingCrewEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().activateDeleteClickActions();
    }

    private void removingGoodsEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().activateRemoveGoodsActions();
    }

    private void rollDiceEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
        StageManager.getInstance().showShipButton(ButtonType.ROLL_DICE);
    }

    private void drawCardEnter() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
    }

    private void endEnter() {
        StageManager.getInstance().showEndResults();
    }


    //==========EXIT STATE ACTIONS==============

    private void startStateExit() {
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
    }

    private void buildingShipFixExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideShipButtons();
    }


    private void populatingShipExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideBottomBar();
        StageManager.getInstance().hideShipButtons();
    }

    private void choosingPlanetExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideBottomBar();
        StageManager.getInstance().hideShipButtons();
    }

    private void movingGoodsExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideBottomBar();
        StageManager.getInstance().hideShipButtons();
    }

    private void activatingExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideShipButtons();
    }

    private void acceptingExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideShipButtons();
    }

    private void calculatingExposedConnectorsExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideShipButtons();
    }

    private void flyingShipFixExit() {
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideShipButtons();
    }

    private void removingBatteriesExit() {
        StageManager.getInstance().removeShipClickActions();
    }

    private void removingCrewExit() {
        StageManager.getInstance().removeShipClickActions();
    }

    private void removingGoodsExit() {
        StageManager.getInstance().removeShipClickActions();
    }

    private void rollDiceExit() {
        StageManager.getInstance().removeShipClickActions();
    }
}
