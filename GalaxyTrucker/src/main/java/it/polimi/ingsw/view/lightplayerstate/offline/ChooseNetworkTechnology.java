package it.polimi.ingsw.view.lightplayerstate.offline;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ChooseNetworkTechnology extends LightPlayerState {


    public ChooseNetworkTechnology(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
        super(playerView, commandRegistry, playerStateName);
        setDefaultLocalCommand(this::networkTechnologyChoice);
    }

    //No need to create local commands in this state, there
    @Override
    protected void initializeLocalCommands() {}


    private void networkTechnologyChoice(String attributes){
        Scanner scanner = new Scanner(attributes);
        try{
            int choice = scanner.nextInt();
            if(choice == 1){
                playerView.createRMIClient();
                playerView.setNetworkTechnology(NetworkTechnology.RMI);
                playerView.transition(PlayerStateName.CHOOSE_NICKNAME.createLightState(playerView, null));
            }
            else if(choice == 2){
                showError("aha you can't, we didn't developed socket yet");
            }
            else{
                showError("Please enter 1 or 2");
            }
        }
        catch(NoSuchElementException e){
            showError("Invalid input");
        } catch (RemoteException | NotBoundException e) {
            showError("Error creating RMI client");
        }
    }
}
