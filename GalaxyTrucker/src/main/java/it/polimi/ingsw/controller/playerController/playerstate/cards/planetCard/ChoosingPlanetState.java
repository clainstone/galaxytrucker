package it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

import java.util.HashMap;



public class ChoosingPlanetState extends PlayerState {

    public ChoosingPlanetState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("CHOOSING_PLANET_STATE", messageBean);
        getPlayer().setPlanetChosen(null);
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingPlanet().isEmpty()) {
                messageBean.setPrompt("All planets have been chosen, wait");
                /*anche in questo caso risulta problematico il fatto che un player potrebbe mandare due comandi di fila e quindi chiamare due volte il turnHandler.
                se non voglio che un comando possa essere eseguito piú volte di fila é necessario fare un clear della commandMap.
                Bisogna fare cosí per tutte le classi sennó problemi di race condition.
                */
                getCommandMap().clear();
                getTurnHandler().handleTurn();
                return;
            }
        }



        //BISOGNA CREARE UNA FUNZIONE CHE AGGIUNGE COMANDO AL REGISTRY DA INVIARE, AGGIUNGE IL COMANDO ALLA MAPPA COMANDI
        grantCommand("CHOOSE", this::choosePlanetCommand);
        messageBean.addCommand("CHOOSE");
        grantCommand("STOP", this::stopChoosingPlanetCommand);
        messageBean.addCommand("STOP");
        messageBean.setPrompt("Choose your planet, or say stop");
        send(messageBean);
    }

    private void choosePlanetCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        HashMap<String, String> map = inputCommand.getAttributesMap();
        GameContextBean gameContextBean = game.getGameContextBean();
        //si ma se non lo sceglie non entra mai in questo ramo , meglio inserirlo nel costruttore
        //getPlayer().setPlanetChosen(null);
        try {
            int index = Integer.parseInt(map.get("index"));
            synchronized (gameContextBean) {
                if(gameContextBean.getRemainingPlanet().containsKey(index)) {
                    Planet planet = gameContextBean.getRemainingPlanet().remove(index);
                    getPlayer().setPlanetChosen(planet);
                    messageBean.setPlayer(getPlayer());
                    send(messageBean);
                    getCommandMap().clear();
                    getTurnHandler().handleTurn();
                    return;
                }
                else{
                    messageBean.setPrompt("Try another planet");
                    send(messageBean);
                    return;
                }
            }

        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid index format");
            send(messageBean);
            return;
        }
        catch (IndexOutOfBoundsException e) {
            messageBean.setPrompt("Invalid index");
            send(messageBean);
            return;
        }

        /*
        MessageBean messageBean = new MessageBean(getPlayer());
        HashMap<String, String> map = message.getAttributesMap();
        GameContextBean gameContextBean = game.getGameContextBean();
        try {
            int index = Integer.parseInt(map.get("index"));
            synchronized (gameContextBean) {
                Planet choosenPlanet = gameContextBean.getRemainingPlanet().get(index);

            }

        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid index format");
            send(messageBean);
            return;
        }
        catch (IndexOutOfBoundsException e) {
            messageBean.setPrompt("Invalid index");
            send(messageBean);
            return;
        }

         */
    }


    private void stopChoosingPlanetCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        messageBean.setPrompt("You stopped choosing planet");
        send(messageBean);
        getCommandMap().clear();
        getTurnHandler().handleTurn();
    }
}
