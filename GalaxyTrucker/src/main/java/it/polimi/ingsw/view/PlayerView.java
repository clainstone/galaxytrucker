package it.polimi.ingsw.view;

//nota: occorre avere la view come file diverso dal ClientController (a differenza dell'esempio della tutor) perché
//il giocatore può scegliere se usare RMI o socket (e quindi, quale ClientController usare

import it.polimi.ingsw.network.VirtualView;

/**
 * Communicates directly with the player.
 * It does so by displaying outputs and by taking in input Strings, and by passing them to the network module in order to be correctly processed.
 * @author Daniele Panza
 */
public class PlayerView implements VirtualView {
    //field clientcontroller

    //costruttore
    //CHIEDE AL GIOCATORE SE VUOLE USARE RMI O SOCKET
    //IN BASE ALLA RISPOSTA CHIAMA IL GIUSTO SETTER

    //setterclientcontrollerRMI
    //COSTRUISCE IL GIUSTO CLIENTCONTROLLER, PASSANDOGLI ANCHE IL SERVERRMI. PER AVERE IL RIFERIMENTO AL SERVERRMI DA PASSARE OCCORRE CERCARE NEL REGISTRO A UN INDIRIZZO DA NOI DECISO (NEL QUALE IL SERVERRMI ANDRA' A INFILARE IL SUO STUB). QUESTO PERO' SEMBRA ESSERE UN PASSAGGIO CHE SI EFFETTUA NEL MAIN ( NON SONO SICURO. FORSE SI PUO' INSERIRE IN QUESTO METODO. PERO' POI RIMANE FISSATO QUESTO INDIRIZZO.)

    //setterclientcontrollerSocket

    //metodo per prendere input (e passarlo al controller)
    //si chiama runcli nel progetto della dragoni, in quanto è effettivamente il 99% della logica della view

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public void displayPrompt(String prompt) {
        //DA FINIRE IMPLEMENTARE
    }

    //metodo per displayare oggetti?


}
