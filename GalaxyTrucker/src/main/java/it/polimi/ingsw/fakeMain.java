package it.polimi.ingsw;

import it.polimi.ingsw.utils.BoxPrinter;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventType;

public class fakeMain {

public static void main(String[] args) {
    Event event = new Event(null, null);

    System.out.println(event.getTimeStamp().toString());

}}
