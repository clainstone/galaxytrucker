package it.polimi.ingsw.messages;

/**
 * Represents a message sent from the server to the view
 */
public class outPutMessage extends Message {
    String prompt;
    public outPutMessage(String type, String sender, String prompt) {
        super(type, sender);
        this.prompt = prompt;
    }
    public outPutMessage() {}

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
