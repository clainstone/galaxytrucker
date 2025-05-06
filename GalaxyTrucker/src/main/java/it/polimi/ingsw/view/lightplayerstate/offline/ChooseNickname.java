package it.polimi.ingsw.view.lightplayerstate.offline;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.InvalidInputException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ChooseNickname extends LightPlayerState {

    public ChooseNickname(PlayerView playerView, CommandRegistry commandRegistry, PlayerStateName playerStateName) {
        super(playerView, commandRegistry, playerStateName );
        createCustomCommandRegistry();
        setDefaultTransition(true);
    }



    //This is used only in this case because the connection to the server doesn't exist yet,
    //so there are no command registry that he can send.
    private void createCustomCommandRegistry() {
        CommandRegistry commandRegistry = new CommandRegistry();
        commandRegistry.addCommand(new CommandDefinition(
                CommandName.CONNECT,
                "[nickname : STRING]",

                //in this case is empty because the name of the player is sent as an attribute of the InputCommand object
                new ArrayList<>(List.of("nickname"))
        ));
        initializeRemoteCommands(commandRegistry);
    }

    /*In this state the only input command that is sent is the nickname
    so it's necessary to set the (momentarily) nickname of the player in
    the playerView instance.
     */
    @Override
    public void acceptCommand(String string) {

        //Sets the momentarily nickname in the playerView
        playerView.setNickname(string);

        //Calls acceptCommand of the super class
        super.acceptCommand(string);

    }


    @Override
    protected void initializeLocalCommands() {
        //no local commands in this state
    }


}
