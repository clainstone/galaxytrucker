package it.polimi.ingsw.client.tui;


import it.polimi.ingsw.client.LocalModel;
import it.polimi.ingsw.client.ViewModelUpdater;

import java.io.IOException;
import java.util.Scanner;

/**
 * Communicates directly with the player.
 * It does so by displaying outputs and by taking in input Strings, and by passing them to the network module in order to be correctly processed.
 *
 * @author Alessandro Palliccia
 */
public class MainTUI {

    public MainTUI(String[] args) throws IOException {
        //Ip, port
        TUIClientController.start(args[0], Integer.parseInt(args[1]));
        ViewModelUpdater.start(TUIClientController.getInstance());
        runCli();
    }

    public static void main(String[] args) throws IOException {
        new MainTUI(args);
    }

    private void runCli() throws IOException {
        Scanner scan = new Scanner(System.in);
        while (true) {
            String string = scan.nextLine();
            TUIClientController.clearScreen();
            if(string.equals("POISON")) break;
            else if(string.equals("clear")) TUIClientController.clearScreen();
            else {
                synchronized (LocalModel.getInstance()) {
                    TUIClientController.getInstance().acceptCommand(string);
                }
            }
        }
    }
}
