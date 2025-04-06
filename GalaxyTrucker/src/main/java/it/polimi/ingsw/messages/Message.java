package it.polimi.ingsw.messages;

import java.util.List;

abstract public class Message {
    private String type;
    private String player;
    private String command;
    List<String> attributesList;

    /**
     * Void constructor used by Jackson framework
     */
    public Message() {}

    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getPlayer() {
        return player;
    }
    
    public void setPlayer(String player) {
        this.player = player;
    }
    
    public String getCommand() {
        return command;
    }
    
    public void setCommand(String command) {
        this.command = command;
    }
    
    public List<String> getAttributesList() {
        return attributesList;
    }
    
    public void setAttributesList(List<String> attributesList) {
        this.attributesList = attributesList;
    }
}
