package it.polimi.ingsw.model.FiniteStateMachine.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.EmptyDeckException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CardLevel;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.visitor.CardVisitor;

public class DrawCardShuffleState extends PlayerState {

    public DrawCardShuffleState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("DRAW_CARD_SHUFFLE");
        MessageBean messageBean = new MessageBean(getPlayer());
        grantCommand("DRAW", this::DrawCardCommand);
        messageBean.addCommand("DRAW");
        grantCommand("SHUFFLE", this::ShuffleDeckCommand);
        messageBean.addCommand("SHUFFLE");
        messageBean.setPrompt("Draw the first Card of this game");
        send(messageBean);

    }


    private void DrawCardCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        FlightBoard flightBoard = game.getFlightBoard();
        SmallDeck gameDeck = flightBoard.getGameDeck();
        Card firstCard = gameDeck.getFirstCard();
        if(firstCard.getLevel().equals(CardLevel.ONE)){
            messageBean.setPrompt("Shuffle the deck until the first Card is of the appropriate level");
            send(messageBean);
            return;
        }
        else{
            try {
                AttributeExtractorVisitor attributeExtractorVisitor = game.getAttributeExtractorVisitor();
                Card drawnCard = gameDeck.drawACard();
                drawnCard.accept(game.getAttributeExtractorVisitor());
                messageBean.setGameContextBean(game.getGameContextBean());
                messageBean.setAttributeExtractorVisitor(attributeExtractorVisitor);
                String prompt = attributeExtractorVisitor.getName() + " has been extracted";
                messageBean.setPrompt(prompt);
                sendToAll(messageBean);
                drawnCard.accept(new CardVisitor(game));
            } catch (EmptyDeckException e) {
                //da finire perché andrebbe nella fase finale di gioco
                throw new RuntimeException(e);
            }
        }
    }

    private void ShuffleDeckCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        FlightBoard flightBoard = game.getFlightBoard();
        SmallDeck gameDeck = flightBoard.getGameDeck();
        try {
            gameDeck.mix();
            messageBean.setPrompt("The deck has been shuffled");
            send(messageBean);
            return;
        }
        catch (EmptyDeckException e) {
            throw new RuntimeException(e);
            //da finire perché andrebbe nella fase finale di gioco
        }
    }
}
