package it.polimi.ingsw.messages;

/**
 * Represents a message sent from the server to the view
 */
public class OutPutMessage extends Message {
    String prompt;
    public OutPutMessage(String type, String sender, String prompt) {
        super(type, sender);
        this.prompt = prompt;
    }
    public OutPutMessage() {}

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
