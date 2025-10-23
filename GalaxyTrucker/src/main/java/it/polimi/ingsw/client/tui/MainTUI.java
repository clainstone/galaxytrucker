package it.polimi.ingsw.client.tui;


import it.polimi.ingsw.client.LocalModel;
import it.polimi.ingsw.client.LocalModelUpdater;

import java.io.IOException;
import java.util.Scanner;

/**
 * Communicates directly with the player.
 * It does so by displaying outputs and by taking in input Strings, and by passing them to the network module in order to be correctly processed.
 *
 * @author Alessandro Palliccia
 */
public class MainTUI {

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     * It starts {@link TUIClientController},{@link LocalModelUpdater} and runs
     * {@link #runCli()}
     *
     * @param args host's address and port used for broadcast
     * @throws IOException
     */
    public MainTUI(String[] args) throws IOException {
        //Ip, port
        TUIClientController.start(args[0], Integer.parseInt(args[1]));
        LocalModelUpdater.start(TUIClientController.getInstance());
        runCli();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static void main(String[] args) throws IOException {
        new MainTUI(args);
    }

    /**
     * waits for an user input, clears the screen {@link TUIClientController#clearScreen()} if asked and then
     * if the input is valid runs the {@link TUIClientController#acceptCommand(String)}, if the input is <b>"POISON"</b>
     * the program ends
     *
     * @throws IOException
     */
    private void runCli() throws IOException {
        Scanner scan = new Scanner(System.in);
        while (true) {
            String string = scan.nextLine();
            TUIClientController.clearScreen();
            if (string.equals("POISON")) break;
            else if (string.equals("clear")) TUIClientController.clearScreen();
            else {
                synchronized (LocalModel.getInstance()) {
                    TUIClientController.getInstance().acceptCommand(string);
                }
            }
        }
    }
}
