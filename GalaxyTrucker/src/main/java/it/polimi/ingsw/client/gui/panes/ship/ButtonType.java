package it.polimi.ingsw.client.gui.panes.ship;

public enum ButtonType {
    STOP("Stop"),
    CHECK_SHIP("Check ship"),
    SHOW_ERRORS("Show your ship errors");

    private String label;
    ButtonType(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }
}
