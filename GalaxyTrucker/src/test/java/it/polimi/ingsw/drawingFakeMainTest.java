package it.polimi.ingsw;

import org.junit.Test;

public class drawingFakeMainTest {

    @Test
    public void drawingFakeMainTest() {
        System.out.println("\u001B[31m" + "drawingTest" + "\u001B[0m");
        System.out.println("\033[0;31m" + "secondtest" + "\033[0m");

        drawingFakeMain prova = new drawingFakeMain();

        System.out.println(prova.printHandCard(""));
    }

}
