package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyDeckException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CardLevel;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;


/**
 * Represents the state in which the leading player is allowed to turn a card during the game.
 */
public class TurnCardState extends PlayerState {

    public TurnCardState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);

    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.D,
                "",
                "draw a card"), this::drawCardCommand);
    }

    @Override
    protected void automaticAction() {

    }
    /**
     * Executes the command to draw a card from the game's deck. If the deck is not empty,
     * the method retrieves the first card. In case of an invalid draw, the deck is shuffled, and an error message is sent.
     * If the deck is empty, an error is logged.
     * @param inputCommand the input command
     */
    private void drawCardCommand(InputCommand inputCommand) {
        SmallDeck gameDeck = game.getFlightBoard().getGameDeck();
        GameContextBean gameContextBean = game.getGameContextBean();
        if (!gameDeck.isEmpty()) {
            Card card = gameDeck.getFirstCard();

            //Means that this is the first card extracted and his level need to be TWO in not trial games
            if(!(card.getLevel().equals(CardLevel.ONE) && isFirstCardExtracted(gameDeck))) {
                gameDeck.removeFirstCard();
                synchronized (gameContextBean) {
                    gameContextBean.setCurrentCard(card);
                }

                //Replaces underscore with space in the card name
                String cardName = card.getName();
                String formattedName = cardName.replace("_", " ");

                registerEvent(LogUtils.get(EventType.CARD_EXTRACTION, formattedName), messageBean);

                //Extracts all attributes from the card to save them in the attribute extractor visitor
                card.accept(game.getAttributeExtractorVisitor());
                messageBean.setFlightBoard(game.getFlightBoard());
                messageBean.setAttributeExtractorVisitor(game.getAttributeExtractorVisitor());
                messageBean.setGameContextBean(gameContextBean);
                sendMessage(null);

                playerFiniteStateMachine.transition(PlayerStateName.WAIT);

                //This executes the transition to the turn handler associated with this card
                card.accept(gameController.getCardVisitor());
            }
            else{

                //Mix the deck because the first card was not of the level of this game
                gameDeck.mix();
                messageBean.setFlightBoard(game.getFlightBoard());
                sendErrorMessage("The first card was not of the level of this game, try again");
            }
        }
        else {
         logger.error("drawCardCommand called with empty deck, bug");
         throw new RuntimeException("drawCardCommand called with empty deck, bug");
        }
    }

    /**
     * Checks if the first card has been extracted from the given game deck.
     * The method verifies whether the number of cardsLevelTwo in the provided deck matches
     * the initial deck size of the flight board.
     * @param gameDeck the deck from which cardsLevelTwo are being drawn
     * @return true if the number of cardsLevelTwo in the deck is equal to the initial
     *         start size of the deck from the flight board, false otherwise
     */
    private boolean isFirstCardExtracted(SmallDeck gameDeck) {
        return gameDeck.size() == game.getFlightBoard().getStartDeckSize();
    }
}
