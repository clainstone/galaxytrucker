package it.polimi.ingsw.utils;

import java.io.Serializable;

public class MyLock implements Serializable {
    private Integer foo;

    public MyLock() {

    }

    public Integer getFoo() {
        return foo;
    }
}
