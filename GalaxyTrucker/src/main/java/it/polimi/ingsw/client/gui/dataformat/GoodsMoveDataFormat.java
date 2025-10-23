package it.polimi.ingsw.client.gui.dataformat;

import java.io.Serializable;

public class GoodsMoveDataFormat implements Serializable {

    private String x;
    private String y;
    private String id;

/*================================CONSTRUCTORS AREA==================================*/
    public GoodsMoveDataFormat(String x, String y, String id) {
        this.x = x;
        this.y = y;
        this.id = id;
    }

/*================================GETTERS AREA==================================*/
    public String getX() {
        return x;
    }

    public String getY() {
        return y;
    }

    public String getIndex() {
        return id;
    }
}
