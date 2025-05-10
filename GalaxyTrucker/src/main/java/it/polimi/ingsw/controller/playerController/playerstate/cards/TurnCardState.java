package it.polimi.ingsw.controller.playerController.playerstate.cards;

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


/**
 * This state is used only the first time that a card is drawn
 */
public class TurnCardState extends PlayerState {

    public TurnCardState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("DRAW_CARD_SHUFFLE", messageBean);
        grantCommand("DRAW", this::DrawCardCommand);
        messageBean.addCommand("DRAW");
        grantCommand("SHUFFLE", this::ShuffleDeckCommand);
        messageBean.addCommand("SHUFFLE");
        messageBean.setPrompt("Draw the first Card of this game");
        send(messageBean);
    }

    //ogni volta che viene estratta una carta si invia l'intero game per comoditá
    private void DrawCardCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        FlightBoard flightBoard = game.getFlightBoard();
        SmallDeck gameDeck = flightBoard.getGameDeck();
        Card firstCard = gameDeck.getFirstCard();
        if (firstCard.getLevel().equals(CardLevel.ONE)) {
            messageBean.setPrompt("Shuffle the deck until the first Card is of the appropriate level");
            send(messageBean);
            return;
        } else {
            try {
                AttributeExtractorVisitor attributeExtractorVisitor = game.getAttributeExtractorVisitor();
                Card drawnCard = gameDeck.drawACard();
                drawnCard.accept(attributeExtractorVisitor);
                //every time a card is extracted a new game json update is sent
                messageBean.setGame(game);
                String prompt = attributeExtractorVisitor.getName() + " has been extracted";
                messageBean.setPrompt(prompt);
                getCommandMap().clear();
                sendToAll(messageBean);
                drawnCard.accept(getGameController().getCardVisitor());
            } catch (EmptyDeckException e) {
                //VA NELLA FASE FINALE DI GIOCO
                throw new RuntimeException(e);
            }
        }
    }

    private void ShuffleDeckCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        FlightBoard flightBoard = game.getFlightBoard();
        SmallDeck gameDeck = flightBoard.getGameDeck();
        try {
            gameDeck.mix();
            messageBean.setPrompt("The deck has been shuffled");
            send(messageBean);
            return;
        } catch (EmptyDeckException e) {
            throw new RuntimeException(e);
            //da finire perché andrebbe nella fase finale di gioco
        }
    }
}
