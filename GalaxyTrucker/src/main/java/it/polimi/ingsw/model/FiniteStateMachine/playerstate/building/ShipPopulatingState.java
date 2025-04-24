package it.polimi.ingsw.model.FiniteStateMachine.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.LastPlayerException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.cards.DrawCardState;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.general.WaitState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.components.Battery;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;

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
        setName("SHIP_POPULATING");
        areHumanPresent = false;
        Ship ship = getShip();
        this.cabins = ship.getCabins();
        this.indexOfCurrentAnalysedCabin = 0;
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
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
        Cabin currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
        HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
        MessageBean messageBean = new MessageBean(getPlayer());
        int number;
        try {
            number = Integer.parseInt(attributesMap.get("number"));
            if (number != 2) {
                messageBean.setPrompt("You can't put this quantity of human, try again");
                send(messageBean);
                return;
            }
            CrewMember crewMember1 = new CrewMember();
            CrewMember crewMember2 = new CrewMember();
            crewMember1.setAlien(false);
            crewMember2.setAlien(false);
            areHumanPresent = true;
            currentCabin.addCrewMember(crewMember1);
            currentCabin.addCrewMember(crewMember2);
            messageBean.setNewlyPlacedComponent(currentCabin);
            if (indexOfCurrentAnalysedCabin < cabins.size() - 1) {
                indexOfCurrentAnalysedCabin++;
                currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
                messageBean.setPrompt("Ok, done. What do you want to put in cabin at" + currentCabin.getCoordinates().toString());
                send(messageBean);
                return;
            } else {
                messageBean.setPrompt("You have finished populating cabins");
                send(messageBean);
                playerFiniteStateMachine.transition(new WaitState(game, playerFiniteStateMachine));
                new Thread(()->{
                    Phaser phaser = playerFiniteStateMachine.getPhaser();
                    phaser.arriveAndAwaitAdvance();
                    phaser.arriveAndAwaitAdvance();
                    FlightRoute flightRoute = getFlightRoute();
                    if(flightRoute.isFirstPlayer(getPlayer())) {
                        playerFiniteStateMachine.transition(new DrawCardState(game, playerFiniteStateMachine));
                    }
                }).start();
                //se il giocatore é il leader allora va subito nello stato per poter scoprire la nuova carta
                //qui va messo un gate
            }
            //da completare

        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        }
    }

    //si puó sistemare qualcosa riguardo a parti di cod
    private void addAlienCommand(InputMessage inputMessage) {
        Cabin currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
        HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
        MessageBean messageBean = new MessageBean(getPlayer());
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
                messageBean.setNewlyPlacedComponent(currentCabin);
                if (indexOfCurrentAnalysedCabin < cabins.size() - 1) {
                    indexOfCurrentAnalysedCabin++;
                    currentCabin = cabins.get(indexOfCurrentAnalysedCabin);
                    messageBean.setPrompt("Ok, done. What do you want to put in cabin at" + currentCabin.getCoordinates().toString());
                    send(messageBean);
                    return;
                }
                else {
                    messageBean.setPrompt("You have finished populating cabins");
                    send(messageBean);
                    playerFiniteStateMachine.transition(new WaitState(game, playerFiniteStateMachine));
                    new Thread(()->{
                        Phaser phaser = playerFiniteStateMachine.getPhaser();
                        phaser.arriveAndAwaitAdvance();
                        phaser.arriveAndAwaitAdvance();
                        FlightRoute flightRoute = getFlightRoute();
                        if(flightRoute.isFirstPlayer(getPlayer())) {
                            playerFiniteStateMachine.transition(new DrawCardState(game, playerFiniteStateMachine));
                        }
                    }).start();
                    //se il giocatore é il primo allora bi
                    //qui va messo un gate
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
