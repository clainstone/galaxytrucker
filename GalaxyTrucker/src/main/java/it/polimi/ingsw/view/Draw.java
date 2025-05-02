package it.polimi.ingsw.view;

/**
 * The Draw interface provides a contract for implementing basic rendering and display functionality
 */
public interface Draw {
    public void showError(String error);
    public void renderCurrentState(String stateName, String command);
    public void executeDrawCommand(String stateName, String command);
    public void renderLastDrawCommand();
}
