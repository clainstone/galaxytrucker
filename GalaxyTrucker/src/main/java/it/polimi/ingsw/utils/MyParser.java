package it.polimi.ingsw.utils;

public class MyParser {


/*================================PUBBLIC METHODS AREA==================================*/
    public static Boolean parseToBoolean(String input) throws IllegalArgumentException {
        if (input.equalsIgnoreCase("true") || input.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(input);
        }
        throw new IllegalArgumentException("Invalid type of game, the game cannot start");
    }

    public static Integer parseToInteger(String input) throws IllegalArgumentException {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer value");
        }
    }

    public static String parseToString(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        return input;
    }

    /**
     * Removes the first token (the substring before the first space) from the given input string.
     *
     * @param input the input string from which the first token will be removed; should not be null
     * @return the remaining part of the string after removing the first token; if the input contains no spaces,
     * an empty string is returned
     */
    public static String removeFirstToken(String input) {
        String[] words = input.split(" ", 2);
        return (words.length > 1) ? words[1] : "";

    }
}
