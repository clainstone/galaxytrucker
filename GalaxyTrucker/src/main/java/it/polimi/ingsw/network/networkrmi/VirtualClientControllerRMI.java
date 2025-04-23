package it.polimi.ingsw.network.networkrmi;

/**
 * Is the interface with which the ServerRMI communicates in order to call methods of the ClientControllerRMI.
 * It is useful to mask all the other methods that the ServerRMI does not need.
 * @author Daniele Panza
 */
public interface VirtualClientControllerRMI {

    //VA DECISO COSA METTERE IN BASE ALLA DECISIONE SU COME IMPLEMENTARE acceptMessageOutput IN ServerRMI
    //aggiornaMappaComandi
    //aggiornaLocalGame
    //mostraPrompt
}
