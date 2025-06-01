package it.polimi.ingsw;

import it.polimi.ingsw.utils.BoxPrinter;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventType;

public class fakeMain {

public static void main(String[] args) {
   StringBuilder builder = new StringBuilder();
    final String PLANET4 = "\uD83C\uDF0F";
   final String SMALL_FIRE = "\uD83E\uDE78";

    final String RED = "\u001B[31m";
    final String GREEN = "\u001B[32m";
   final String YELLOW = "\u001B[33m";
    final String BATTERY = "\uD83D\uDD0B";
   builder.append("Ciao");
   builder.append(YELLOW).append(" \u25A0").append(" \u25A0");
   System.out.println(BoxPrinter.printBoxes(builder));


   System.out.println("|      |\n" +
           "|   \uD83E\uDE78 |");


}}
