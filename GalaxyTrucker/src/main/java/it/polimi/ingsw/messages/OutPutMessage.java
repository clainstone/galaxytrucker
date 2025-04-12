package it.polimi.ingsw.messages;

/**
 * Represents a message sent from the server to the view
 * @deprecated
 */
public class OutPutMessage extends Message {
    String prompt;
    String receiver;//di troppo, da togliere
    public OutPutMessage(String type, String sender, String prompt, String receiver) {
        super(type, sender);
        this.prompt = prompt;
        this.receiver = receiver;
    }

    /**
     * No-args constructor
     */
    public OutPutMessage() {}

    /**
     * Gets the prompt of this message, used notify player the outcome of their actions
     * @return the reference to this message prompt
     */
    public String getPrompt() {
        return prompt;
    }

    /**
     * Sets the prompt for this message. The prompt is used to notify the player
     * of the outcome of their actions or any other relevant information.
     * @param prompt the string containing the new prompt message to be set
     */
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    /**
     * Gets the receiver of this message
     * @return a reference of the String representing the receiver of this message
     */
    public String getReceiver() {
        return receiver;
    }

    /**
     * Sets the receiver for this message
     * @param receiver the string containing the new receiver to be set
     */
    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }



}
