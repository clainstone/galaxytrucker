package it.polimi.ingsw.client.gui.panes.flightboard;

public class RocketPositionPanePosition {

    private int ordinal;
    private double value_x;
    private double value_y;

/*================================CONSTRUCTORS AREA==================================*/
    public RocketPositionPanePosition() {
    }

/*================================GETTERS AREA==================================*/
    public int getOrdinal() {
        return ordinal;
    }

    public double getValue_x() {
        return value_x;
    }

    public double getValue_y() {
        return value_y;
    }

//*================================SETTERS AREA==================================*/
    public void setOrdinal(int ordinal) {
        this.ordinal = ordinal;
    }
}
