package it.polimi.ingsw.network;

//interfaccia per il controller. Viene estesa sia da ClientControllerRMI che ClientControllerSocket.
//La view ha un riferimento a questa interfaccia

/**
 * Is the interface with which the View communicates in order to call methods of the ClientController.
 * It is useful to mask all the other methods that the View does not need.
 * @author Daniele Panza
 */
public interface VirtualClientController {
    //acceptMessageView
}
