package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Handles the turns during of planet card.
 */
public class PlanetCardTurnHandler extends TurnHandler {

    private int playerThatChosenPlanet;
    private PlanetCardTurnPhase currentPhase;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor and also sets the currentPhase and Attributes.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public PlanetCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);

        currentPhase = PlanetCardTurnPhase.CHOOSING_PLANET;

        registeredPlayers = 0;
        playerThatChosenPlanet = 0;
    }

    /**
     * Cleans up planet-related information for all active players in the game.
     */
    private void cleanupPlanetInfos() {

        //Infos about current taken planets are stored in the GameContextBean.
        GameContextBean gameContextBean = game.getGameContextBean();
        ArrayList<Planet> planetList = game.getAttributeExtractorVisitor().getPlanetList();
        ArrayList<Player> players = game.getActivePlayerList();
        for (Player p : players) {

            //Resets for every player choice attributes
            p.setChosenPlanet(null);
            p.setGoodsToLoad(null);
        }

        //Adds card planets to the GameContextBean
        HashMap<Integer, Planet> remainingPlanet = new HashMap<>();
        int i = 0;
        for (Planet planet : planetList) {
            remainingPlanet.put(i, planet);
            i++;
        }
        gameContextBean.setRemainingPlanet(remainingPlanet);
    }

    /**
     * Adjusts the positions of all players who have chosen a planet by moving them back by reverse order
     * based on the number of lost days specified in the planet card
     */
    private void moveBackPlayers() {

        //This time players are iterated in reverse order.
        String currentPlayerNick = getLastPlayer();
        while (currentPlayerNick != null) {
            Player player = game.getPlayerByNickname(currentPlayerNick);
            if (player.getChosenPlanet() != null) {
                int lostDays = game.getAttributeExtractorVisitor().getLostDays();
                game.getFlightBoard().addPlayerPos(currentPlayerNick, -lostDays);

                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, currentPlayerNick);
                send(messageBean);

            }
            currentPlayerNick = getPreviousPlayer(currentPlayerNick);
        }
    }

    /**
     * This method manages the transition between player turns during the phase where
     * players select planets.
     */
    private void handleChoosingPlanetPhase() {

        //Gets the name of the next player in flight order.
        String nextPlayerName = getNextPlayer(currentPlayerName);
        if (nextPlayerName != null) {
            currentPlayerName = nextPlayerName;
            Player nextPlayer = game.getPlayerByNickname(nextPlayerName);

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "choose a planet"), messageBean, nextPlayer.getNickname());
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(nextPlayer).transition(PlayerStateName.CHOOSING_PLANET);
        } else {
            currentPhase = PlanetCardTurnPhase.MOVING_GOODS;

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.PHASE_END, "Choosing planet phase"), messageBean);
            registerEvent(LogUtils.get(EventType.PHASE_START, "Moving goods phase"), messageBean);
            send(messageBean);

            registeredPlayers = 0;
            ArrayList<Player> players = new ArrayList<>(game.getActivePlayerList());
            for (Player p : players) {

                //If the player effectively chose a planet, he is moved to the state where he can move goods.
                if (p.getChosenPlanet() != null) {
                    playerThatChosenPlanet++;

                    MessageBean messageBean1 = new MessageBean();
                    registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "move goods from the planet"), messageBean1, p.getNickname());
                    send(messageBean1);


                    gameController.getPlayerFiniteStateMachine(p).transition(PlayerStateName.MOVING_GOODS);
                }
            }

            //If no player chose a planet, the processing of this card ends.
            if (playerThatChosenPlanet == 0) {

                MessageBean messageBean1 = new MessageBean();
                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Planet Card"), messageBean1);
                send(messageBean1);

                coreFunction();


            }
        }
    }

    /**
     * Handles the phase of the game where goods are moved.
     */
    private void handleMovingGoodsPhase() {
        registeredPlayers++;

        //If every player that has chosen a planet stopped to move goods,
        //he is moved back in the flight route and the processing of the card ends.
        if (registeredPlayers == playerThatChosenPlanet) {
            moveBackPlayers();

            MessageBean messageBean1 = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Planet Card"), messageBean1);
            send(messageBean1);

            coreFunction();
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * it looks at the card's current phase, if it's {@link PlanetCardTurnPhase#CHOOSING_PLANET} it executes the {@link #handleChoosingPlanetPhase()},
     * if it's the {@link PlanetCardTurnPhase#MOVING_GOODS} phase it executes the {@link #handleMovingGoodsPhase()}.
     */
    @Override
    protected void handle() {
        switch (currentPhase) {
            case CHOOSING_PLANET -> handleChoosingPlanetPhase();
            case MOVING_GOODS -> handleMovingGoodsPhase();
        }
    }

    /**
     * cleans up the planet for each player then sets the {@link PlayerStateName#CHOOSING_PLANET}.
     */
    @Override
    public void start() {

        //Cleans planet-related information for all active players in the game.
        cleanupPlanetInfos();

        //Gets the first player in flight order and sets it as the current player.
        String firstPlayerNick = getFirstPlayer();
        currentPlayerName = firstPlayerNick;
        Player player = game.getPlayerByNickname(firstPlayerNick);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "choose a planet"), messageBean, player.getNickname());
        messageBean.setGameContextBean(game.getGameContextBean());
        send(messageBean);

        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.CHOOSING_PLANET);
    }

    /**
     * Enum that represents the different phases of the planet card turn.
     */
    enum PlanetCardTurnPhase {
        CHOOSING_PLANET, MOVING_GOODS
    }


}
