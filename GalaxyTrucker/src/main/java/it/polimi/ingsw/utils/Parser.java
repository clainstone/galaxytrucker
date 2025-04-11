package it.polimi.ingsw.utils;

import java.text.ParseException;

public class Parser {


    public static Boolean parseToBoolean(String input) throws IllegalArgumentException {
        if(input.equalsIgnoreCase("true") || input.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(input);
        }
        throw new IllegalArgumentException("Invalid type of game, the game cannot start");
    }
}
