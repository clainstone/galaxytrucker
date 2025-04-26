package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.controller.playerController.playerstate.cards.DrawCardState;
import it.polimi.ingsw.controller.playerController.playerstate.general.WaitState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.Battery;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.Phaser;

public class ShipPopulatingState extends PlayerState {
    private ArrayList<Cabin> cabins;
    private int indexOfCurrentAnalysedCabin;
    private boolean areHumanPresent;
    private boolean isPurpleAlienPresent;
    private boolean isBrownAlienPresent;

    public ShipPopulatingState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("SHIP_POPULATING", messageBean);
        areHumanPresent = false;
        Ship ship = getShip();
        this.cabins = ship.getCabins();
        this.indexOfCurrentAnalysedCabin = 0;
        chargeBatteries();
        grantCommand("HUMAN", this::addHumanCommand);
        messageBean.addCommand("HUMAN");
        grantCommand("ALIEN", this::addAlienCommand);
        messageBean.addCommand("ALIEN");
        Cabin currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
        messageBean.setPrompt("What do you want to put in cabin at" + currentCabin.getCoordinates().toString());
        send(messageBean);
    }

    private void addHumanCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputMessage.getMessageId());
        Cabin currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
        try {
            CrewMember crewMember1 = new CrewMember();
            CrewMember crewMember2 = new CrewMember();
            crewMember1.setAlien(false);
            crewMember2.setAlien(false);
            areHumanPresent = true;
            currentCabin.addCrewMember(crewMember1);
            currentCabin.addCrewMember(crewMember2);
            messageBean.setNewlyPlacedComponent(currentCabin);
            messageBean.setPlayer(getPlayer());
            if (indexOfCurrentAnalysedCabin < cabins.size() - 1) {
                indexOfCurrentAnalysedCabin++;
                messageBean.setPrompt("Ok, done. What do you want to put in cabin at" + cabins.get(indexOfCurrentAnalysedCabin).getCoordinates().toString());
                send(messageBean);
                return;
            } else {
                messageBean.setPrompt("You have finished populating cabins");
                send(messageBean);
                /*una possibile alternativa é lasciare il player in questo stato ma togliergli tutti i comandi (stato di wait celato) : non puó fare niente finché il turnHandler
                non gli assegna un nuovo stato*/
                getCommandMap().clear();
                getTurnHandler().handleTurn();
                return;
            }
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        }
    }

    //si puó sistemare qualcosa riguardo a parti di cod
    private void addAlienCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputMessage.getMessageId());
        Cabin currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
        HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
        if (currentCabin.getModules().isEmpty()) {
            messageBean.setPrompt("You can't put aliens in a cabin without connected alien modules");
            send(messageBean);
            return;
        }
        try {
            AlienColor alienColor = AlienColor.valueOf(attributesMap.get("color"));
            if(!areHumanPresent && indexOfCurrentAnalysedCabin == cabins.size() - 1) {
                messageBean.setPrompt("You can't populate your ship with only aliens, insert a human");
                send(messageBean);
                return;
            }
            else if(currentCabin.getIsStarter()) {
                messageBean.setPrompt("You can't put an alien in your starter cabin");
                send(messageBean);
                return;
            }
            else if (currentCabin.isCertainModulePresent(alienColor) && !isGivenAlienAlreadyPresent(alienColor)) {
                Alien alien = new Alien(alienColor);
                currentCabin.addCrewMember(alien);
                messageBean.setPlayer(getPlayer());
                if (indexOfCurrentAnalysedCabin < cabins.size() - 1) {
                    indexOfCurrentAnalysedCabin++;
                    messageBean.setPrompt("Ok, done. What do you want to put in cabin at" + cabins.get(indexOfCurrentAnalysedCabin).getCoordinates().toString());
                    send(messageBean);
                    return;
                }
                else {
                    messageBean.setPrompt("You have finished populating cabins");
                    send(messageBean);
                    getCommandMap().clear();
                    getTurnHandler().handleTurn();
                    return;
                }
            } else if (!currentCabin.isCertainModulePresent(alienColor)) {
                messageBean.setPrompt("You can't put this aliens in a cabin without a connected module of that color");
                send(messageBean);
                return;
            } else {
                messageBean.setPrompt("This color of alien is already present in your ship");
                send(messageBean);
                return;
            }

        } catch (IllegalArgumentException e) {
            messageBean.setPrompt("Invalid color");
            send(messageBean);
            return;
        }
    }

    private boolean isGivenAlienAlreadyPresent(AlienColor alienColor) {
        if (alienColor.equals(AlienColor.BROWN)) return isBrownAlienPresent;
        return isPurpleAlienPresent;
    }


    private void chargeBatteries(){
        Ship ship = getShip();
        ArrayList<Battery> batteryList = ship.getBatteriesContainer();
        for(Battery battery : batteryList){
            int maxCharge = battery.getMaxCharge();
            battery.setCurrentCharge(maxCharge);
        }
    }
}
