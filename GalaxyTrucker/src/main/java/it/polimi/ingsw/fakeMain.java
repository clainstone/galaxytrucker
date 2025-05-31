package it.polimi.ingsw;

import it.polimi.ingsw.view.tui.BoxPrinter;

public class fakeMain {

public static void main(String[] args) {
    StringBuilder builder = new StringBuilder();
    builder.append("Hello World!").append("\n");
    builder.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder.append("rgthsdfg").append("\n");

    StringBuilder builder1 = new StringBuilder();
    builder1.append("Hello World!").append("\n");
    builder1.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder1.append("rgthsdfg").append("\n");
    builder1.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder1.append("rgthsdfg").append("\n");
    builder1.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder1.append("rgthsdfg").append("\n");



    StringBuilder builder2 = new StringBuilder();
    builder2.append("Hello World!").append("\n");
    builder2.append("sdfghdsfghsfrgthsrfytghwsrythrfffffffffffffffffffffffffffffffffffffffy").append("\n");
    builder2.append("rgthsdfg").append("\n");
    builder2.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder2.append("rgthsdfg").append("\n");
    builder2.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder2.append("rgthsdfg").append("\n");
    builder2.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder2.append("rgthsdfg").append("\n");
    builder2.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder2.append("rgthsdfg").append("\n");
    builder2.append("sdfghdsfghsfrgthsrfytghwsrythry").append("\n");
    builder2.append("rgthsdfg").append("\n");
    builder2.append("aooooooooooo");

    StringBuilder builder3 = new StringBuilder();



    System.out.println(BoxPrinter.printBoxes(builder, builder2, builder3).toString());

}}
