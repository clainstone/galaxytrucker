package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Card.Direction;
import javafx.beans.value.ChangeListener;
import javafx.stage.Stage;

import java.util.HashMap;

public class StateActionHandler {

    private static StateActionHandler instance;
    private final HashMap<PlayerStateName, Runnable> onStateEnterActions;
    private final HashMap<PlayerStateName, Runnable> onStateExitActions;
    private final ChangeListener<PlayerStateName> stateNameChangeListener;

    private StateActionHandler() {
        onStateEnterActions = new HashMap<>();
        onStateExitActions = new HashMap<>();
        mapStateEnterActions();
        mapOnStateExitActions();
        stateNameChangeListener = (obs, oldVal, newVal) -> {
            if(newVal != null && newVal != oldVal){
                executeOnExitAction(oldVal);
                executeOnEnterAction(newVal);
            }
        };
        GUIClientController.getInstance().getCurrentState().addListener(stateNameChangeListener);
    }

    public static StateActionHandler getInstance() {
        if (instance == null)
            instance = new StateActionHandler();
        return instance;
    }

    public void dispose(){
        GUIClientController.getInstance().getCurrentState().removeListener(stateNameChangeListener);
    }

    private void executeOnEnterAction(PlayerStateName playerStateName) {
        if (onStateEnterActions.get(playerStateName) != null) {
            onStateEnterActions.get(playerStateName).run();
        }
    }

    private void executeOnExitAction(PlayerStateName playerStateName){
        if(onStateExitActions.get(playerStateName) != null){
            onStateExitActions.get(playerStateName).run();
        }
    }


    private void mapStateEnterActions() {
        onStateEnterActions.put(PlayerStateName.PLACING_ROCKET, this::placingRocketEnter);
        onStateEnterActions.put(PlayerStateName.EMPTY_HAND, this::emptyHandEnter);
        onStateEnterActions.put(PlayerStateName.CHECK_SHIP, this::checkShipEnter);


    }

    private void mapOnStateExitActions(){
        onStateExitActions.put(PlayerStateName.START, this::startStateExit);
    }


    //-----ENTER STATE ACTIONS-----

    private void emptyHandEnter(){
        StageManager.getInstance().activateRocketPositionSelection();
    }

    private void placingRocketEnter(){
        StageManager.getInstance().hideSmallDecks();
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().removeHeapPanesClickActions();
        StageManager.getInstance().showStage(StageNames.FLIGHT_BOARD_STAGE, Direction.BOTTOM);
    }

    private void checkShipEnter(){
        StageManager.getInstance().deactivateRocketPositionSelection();
        StageManager.getInstance().hideSmallDecks();
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().removeHeapPanesClickActions();
        StageManager.getInstance().showCheckShipButtons();
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
    }

    /*
    private void buildingShipFixEnter(){
        StageManager.getInstance().activateDeleteClickActions();
    }

    private void populatingShipEnter(){
        StageManager.getInstance().activatePopulatingShipClickActions();
        StageManager.getInstance().showCrewMembersBottomBar();
        ShipButtonController.getInstance().showStopButton();
    }

     */

    //-----EXIT STATE ACTIONS-----
/*

    private void choosingRocketExit(){
        StageManager.getInstance().hideRemainigRockets();
    }


 */
    private void startStateExit(){
        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.TOP);
    }
/*
    private void buildingShipFixExit(){
        StageManager.getInstance().removeShipClickActions();
        ShipButtonController.getInstance().hideCheckShipButtons();
    }

    private void populatingShipExit(){
        StageManager.getInstance().removeShipClickActions();
        StageManager.getInstance().hideCrewMembersBottomBar();
        ShipButtonController.getInstance().hideStopButton();
    }

 */







}
