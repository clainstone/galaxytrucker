package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;

import java.util.ArrayList;

/**
 * Represents a specific state that is responsible
 * for handling the player's ship when it needs to be fixed. During this state, the
 * player must select a connected component of the ship to preserve, while all other
 * disconnected components will be removed from the ship.
 */
public class FlyingShipFixState extends PlayerState {

    /**
     * Class constructor that also checks if the player is online and calculates ConnectedComponents.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     *
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     *
     */
    public FlyingShipFixState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();

        //Computes connected components of this ship.
        getPlayer().getShip().calculateConnectedComponents();


    }

    /**
     * initializes default PlayerState's command and adds CH (selectSegmentCommand) command
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHOOSE,
                "<x> <y>",
                "select a coordinate of the branch of the ship segment you intend to preserve"), this::selectSegmentCommand);
    }

    /**
     *
     */
    @Override
    protected void automaticAction() {
        //Selects the first disconnected branch of the ship
        ArrayList<ArrayList<Coordinates>> components = getPlayer().getShip().getConnectedComponent();
        if(components!=null && components.size()>1){

            //Retrieves the first coordinate of the first connected component to choose that component
            Coordinates firstCoordinate = components.getFirst().getFirst();
            //Gets the list of coordinates of other connected components
            ArrayList<Coordinates> toBeRemoved = coordinatesToBeRemoved(firstCoordinate);

            //Removes all ship component not contained in the fragment of the ship that the player desires to keep
            removeAllComponents(toBeRemoved);
            messageBean.setPlayer(getPlayer());
            sendMessage(null,true);
            handleTurn();
        }
        else{
            throw new RuntimeException("Invalid behavior");
        }
    }

    /**
     * Executes the command to select a segment of a ship based on the provided input.
     * This method interprets the player's input coordinates, validates their presence
     * in the ship components, and removes unwanted segments. If the input is invalid,
     * an appropriate error message is sent.
     *
     * @param inputCommand the command input containing the player's specified coordinates
     */
    private void selectSegmentCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {
            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            Coordinates coordinates = new Coordinates(x, y);
            if(isPresent(coordinates)) {

                //Gets the list of coordinates of other connected components
                ArrayList<Coordinates> toBeRemoved = coordinatesToBeRemoved(coordinates);

                //Removes all ship component not contained in the fragment of the ship that the player desires to keep
                removeAllComponents(toBeRemoved);
                messageBean.setPlayer(getPlayer());
                sendMessage(null,true);
                handleTurn();
            }
            else{
                game.setPlayer(memento);
                sendErrorMessage("Invalid coordinates, there is no component at that coordinates");
            }
        }
        catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid input");
        }
    }

    /**
     * Determines the list of coordinates to be removed based on the provided coordinate.
     * The method examines connected components of the player's ship and identifies
     * all components that do not contain the given coordinate.
     * @param coordinate the coordinate to check against the ship's connected components
     * @return an ArrayList of Coordinates representing the components to be removed,
     *         or null if an error occurred
     */
    private ArrayList<Coordinates> coordinatesToBeRemoved(Coordinates coordinate){
        ArrayList<Coordinates> tmp = new ArrayList<>();
        ArrayList<ArrayList<Coordinates>> components = getPlayer().getShip().getConnectedComponent();
        if(components!=null && components.size()>1){
            for(ArrayList<Coordinates> component: components){
                if(!component.contains(coordinate)){
                    tmp.addAll(component);
                }
            }
            return tmp;
        }
        else{
            throw new RuntimeException("Invalid behaviour");
        }
    }

    /**
     * Checks whether the given coordinate is present in any of the connected components
     * of the player's ship or not.
     * @param coordinate the Coordinates object to check for presence in the connected components
     * @return true if the given coordinate is found in any of the connected components;
     *         false if it is not found
     * @throws NullPointerException if the connected components list is null
     */
    private boolean isPresent(Coordinates coordinate){
        ArrayList<ArrayList<Coordinates>> components = getPlayer().getShip().getConnectedComponent();
        if(components!=null && components.size()>1){
            for(ArrayList<Coordinates> component: components){
                if(component.contains(coordinate)){
                    return true;
                }
            }
            return false;
        }
        else{
            throw new IllegalStateException();
        }
    }

    /**
     * Removes all components from the player's ship at the specified coordinates.
     * Each component at the provided coordinates is set to a non-soldered state
     * and then removed from the ship to be put in the ship discard.
     * @param coordinates the list of coordinates on the ship where components will be removed
     */
    private void removeAllComponents(ArrayList<Coordinates> coordinates){
        try{
            for(Coordinates coordinate: coordinates){
                ShipComponent shipComponent = getPlayer().getShip().getComponentAt(coordinate);
                shipComponent.setIsSoldered(false);
                getPlayer().getShip().removeComponentAt(coordinate);
                getPlayer().getShip().getShipDiscart().addComponent(shipComponent);

                //Logs the message
                registerEvent(LogUtils.get(EventType.REMOVE_COMPONENT, xConverterReverse(coordinate.getX()), yConverterReverse(coordinate.getY())), messageBean);
            }
        } catch (InvalidIndexException | SolderedComponentException | EmptyCoordinatesException e) {
            logger.error("Invalid behavior");
            throw new RuntimeException(e);
        }
    }

}
