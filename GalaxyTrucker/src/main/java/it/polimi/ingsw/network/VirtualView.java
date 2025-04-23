package it.polimi.ingsw.network;

/**
 * Is the interface with which the ClientController communicates in order to call methods of the View.
 * It is useful to mask all the other methods that the ClientController does not need.
 * @author Daniele Panza
 */
public interface VirtualView {
    //displayPrompt
    //display parte del model?

    /**
     * Displays a String prompt to the screen of the player.
     * @param prompt the prompt to be displayed
     */
    void displayPrompt(String prompt);
}
