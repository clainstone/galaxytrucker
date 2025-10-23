package it.polimi.ingsw.utils;

import java.io.Serializable;

public class MyLock implements Serializable {
    private Integer foo;

/*================================CONSTRUCTORS AREA==================================*/
    public MyLock() {

    }

/*================================GETTERS AREA==================================*/
    public Integer getFoo() {
        return foo;
    }
}
