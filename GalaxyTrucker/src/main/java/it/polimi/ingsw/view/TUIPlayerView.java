package it.polimi.ingsw.view;

//nota: occorre avere la view come file diverso dal ClientController (a differenza dell'esempio della tutor) perché
//il giocatore può scegliere se usare RMI o socket (e quindi, quale ClientController usare

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.network.networkrmi.ClientRMI;
import it.polimi.ingsw.network.networkrmi.VirtualViewRMI;

/**
 * Communicates directly with the player.
 * It does so by displaying outputs and by taking in input Strings, and by passing them to the network module in order to be correctly processed.
 * @author Daniele Panza
 */
public class TUIPlayerView implements PlayerView {
    private DrawTui drawTui;
    private LightPlayerState lightPlayerState;
    private Game localGame;
    private ClientRMI clientRMI;

    public TUIPlayerView() {

    }

    @Override
    public void updateViewModel(MessageBean message) {

    }
}
