package it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.playerController.playerstate.general.WaitState;
import it.polimi.ingsw.model.Game.Game;

import java.util.HashMap;

public class ChoosingPlanetState extends PlayerState {

    public ChoosingPlanetState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("CHOOSING_PLANET_STATE");
        MessageBean messageBean = new MessageBean(getPlayer());
        GameContextBean gameContextBean = new GameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingPlanet().isEmpty()) {
                messageBean.setPrompt("All planets have been chosen, wait");
                playerFiniteStateMachine.transition(new WaitState(game, playerFiniteStateMachine));
            }
        }
        setName("CHOOSING_PLANET_STATE");
        grantCommand("CHOOSE", this::choosePlanetCommand);
        messageBean.addCommand("CHOOSE");
        messageBean.setPrompt("Choose your planet");
        send(messageBean);
    }


    private void choosePlanetCommand(InputMessage message) {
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
    }
}
