package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.request.RequestsRegistry;
import it.polimi.ingsw.messages.InputCommand;

import java.util.concurrent.atomic.AtomicInteger;

public class CommandGenerator {


    private static CommandGenerator instance;
    private final int START_ID_MAX_VALUE = (int) 10e6;
    private final AtomicInteger incrId;

    private CommandGenerator() {
        incrId = new AtomicInteger(START_ID_MAX_VALUE);
    }

    public static CommandGenerator getInstance() {
        if(instance == null) {
            instance = new CommandGenerator();
        }
        return instance;
    }


    public void chooseNetworkTechnologyCommand(int network){
        GUIClientController.getInstance().chooseNetworkTechnology(network);
    }

    public void connectCommand(String nickname, Request request){
        prepareRequest(request);
        GUIClientController.getInstance().setNickname(nickname);
        InputCommand inputCommand = createInputCommand(CommandName.CONN, "");
        GUIClientController.getInstance().connect(inputCommand);
    }

    public void reconnectCommand(String nickname, Request request){
        prepareRequest(request);
        GUIClientController.getInstance().setNickname(nickname);
        InputCommand inputCommand = createInputCommand(CommandName.RECONN, "");
        GUIClientController.getInstance().reconnect(inputCommand);
    }

    public void disconnectCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.DIS, "");
        GUIClientController.getInstance().disconnect(inputCommand);
    }

    public void gameChoiceCommand(Request request, String isTrial, String playerNumber){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHOOSE, spaceStrings(playerNumber,isTrial));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void checkShipCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHECK, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void removeTileFromHandCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void placeTileCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.SET, spaceStrings(x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void leaveTileCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void placeRocketCommand(Request request, String pos){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.PR, spaceStrings(pos));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void bookTileCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.BOOK, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void startTimerCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.TIMER, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void discardPileInHandCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.DP, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void drawCoveredTileCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.DC, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void drawUncoveredTileCommand(Request request, String id){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.DU, spaceStrings(id));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void removeTileFromShipCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, spaceStrings(x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void rotateTileCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RT, spaceStrings(x,y,"90"));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void peekPileCommand(Request request, String index){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.PP, spaceStrings(index));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void placeBookedTileCommand(Request request, String index, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.PBC, spaceStrings(index,x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void placeHumanCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.HUMAN, spaceStrings(x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void placeAlienCommand(Request request, String x, String y, String color){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.ALIEN, spaceStrings(x,y,color));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void stopCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.STOP, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void activateCannonCommand(Request request, String xCannon, String yCannon, String xBattery, String yBattery){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.AC, spaceStrings(xCannon,yCannon,xBattery,yBattery));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void choosePlanetCommand(Request request, String index){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHOOSE, spaceStrings(index));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void moveGoodFromACardCommand(Request request, String indexOnTheCard, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.SET, spaceStrings(indexOnTheCard,x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void removeGoodFromShipCommand(Request request,String index, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, spaceStrings(index,x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void moveGoodInTheShipCommand(Request request, String indexOnCargoBay, String xStart, String yStart, String xEnd,String yEnd){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.MOVE, spaceStrings(indexOnCargoBay,xStart,yStart,xEnd,yEnd));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void acceptRewardCommand(Request request, String decision){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHOOSE, spaceStrings(decision));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void activateEngineCommand(Request request, String xEngine, String yEngine, String xBattery, String yBattery){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.AE, spaceStrings(xEngine,yEngine,xBattery,yBattery));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void activateShieldCommand(Request request, String xShield, String yShield, String xBattery, String yBattery){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.AS, spaceStrings(xShield,yShield,xBattery,yBattery));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void calculateExposedConnectorsCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CALC, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void chooseToLandCommand(Request request, String decision){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHOOSE, spaceStrings(decision));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void selectShipFragmentCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHOOSE, spaceStrings(x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void removeBatteryCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, spaceStrings(x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void removeCrewCommand(Request request, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, spaceStrings(x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void removeGoodCommand(Request request, String index, String x, String y){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.RM, spaceStrings(index,x,y));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void rollDiceCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.ROLL, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void drawCardCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.DRAW, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void chooseRocketCommand(Request request, String color){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.CHOOSE, spaceStrings(color));
        GUIClientController.getInstance().execute(inputCommand);
    }

    public void startGameCommand(Request request){
        prepareRequest(request);
        InputCommand inputCommand = createInputCommand(CommandName.START, "");
        GUIClientController.getInstance().execute(inputCommand);
    }

    private InputCommand createInputCommand(CommandName commandName, String attributes) {
        String nickname = GUIClientController.getInstance().getNickname();
        InputCommand inputCommand = new InputCommand();
        inputCommand.setCommand(commandName);
        inputCommand.setSender(nickname);
        inputCommand.setAttributes(attributes);
        inputCommand.setMessageId(incrId.get());
        return inputCommand;
    }

    private void prepareRequest(Request request){
        incrId.incrementAndGet();
        request.setId(incrId.get());
        RequestsRegistry.getInstance().addRequest(request);
    }

    private String spaceStrings(String... strings){
        StringBuilder sb = new StringBuilder();
        for(String s : strings){
            sb.append(s);
            sb.append(" ");
        }
        return sb.toString().trim();
    }



}
