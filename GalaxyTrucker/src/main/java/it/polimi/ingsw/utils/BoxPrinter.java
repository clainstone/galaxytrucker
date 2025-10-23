package it.polimi.ingsw.utils;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * This class provides utilities for generating a boxed text display by formatting strings
 * within a box-like structure.
 *
 * @author Alessandro Palliccia
 * @author Daniele Panza
 */
public class BoxPrinter {

    //Blank spaces between the text and left/right sides
    private static final int LEFT_PADDING = 1;
    private static final int RIGHT_PADDING = 1;

    private static final String SEPARATOR_HORIZ = "─";
    private static final String SEPARATOR_VERT = "│";
    private static final String PADDING_CHAR = " ";

    private static final String TOP_LEFT_CORNER = "┌";
    private static final String TOP_RIGHT_CORNER = "┐";
    private static final String BOTTOM_LEFT_CORNER = "└";
    private static final String BOTTOM_RIGHT_CORNER = "┘";

    private static final String NEWLINE = "\n";
    private static final String SPACE = " ";


/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Combines multiple StringBuilder objects, each representing a text box, into a unified representation.
     * Each box is printed line by line, with appropriate alignment and formatting.
     *
     * @param boxes an array of StringBuilder objects, where each object contains the text to be framed as a box
     * @return a StringBuilder containing the combined boxed representation of all input boxes
     */
    public static StringBuilder printBoxes(StringBuilder... boxes) {
        StringBuilder builder = new StringBuilder();

        ArrayList<StringBuilder> singleBoxes = new ArrayList<>();
        for (StringBuilder box : boxes) {

            //If the box is empty, skip it
            if (box != null && !box.isEmpty()) singleBoxes.add(printSingleBox(box));
        }

        ArrayList<ArrayList<String>> boxesLines = new ArrayList<>();
        for (StringBuilder singleBox : singleBoxes) {
            ArrayList<String> boxLines = toArray(singleBox);
            boxesLines.add(boxLines);
        }

        int maxArrayLength = findLongestArrayLength(boxesLines);

        addPaddingLines(boxesLines, maxArrayLength);

        int lineIndex = 0;


        while (lineIndex < maxArrayLength) {
            for (ArrayList<String> lines : boxesLines) {
                builder.append(lines.get(lineIndex));
            }
            lineIndex++;
            builder.append(NEWLINE);
        }

        return builder;
    }

    /**
     * Generates a single boxed representation of the text contained in the provided StringBuilder.
     * Each line of the input text is enclosed in box borders, with appropriate padding and alignment.
     *
     * @param stringBuilder the StringBuilder containing the text to be enclosed in the box
     * @return a new StringBuilder containing the formatted boxed representation of the text
     */
    public static StringBuilder printSingleBox(StringBuilder stringBuilder) {
        ArrayList<String> lines = toArray(stringBuilder);
        int maxLengthLine = findLongestLine(lines);

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            //Need to prent the upper horizontal side of the box
            if (i == 0) {
                //This is the case when the string builder passed to this function has only one line of text.
                //This is both the first and the last line
                if (lines.size() == 1) {
                    printSingleBoxRaw(result, maxLengthLine, lines.get(i), true, true);
                } else {
                    printSingleBoxRaw(result, maxLengthLine, lines.get(i), true, false);
                }
            }
            //Need to prent the lower horizontal side of the box
            else if (i == lines.size() - 1) {
                printSingleBoxRaw(result, maxLengthLine, lines.get(i), false, true);
            }
            //Normal raw of the box
            else {
                printSingleBoxRaw(result, maxLengthLine, lines.get(i), false, false);
            }
        }
        return result;
    }

    /**
     * Combines multiple StringBuilder objects into a unified box representation.
     * The box is printed line by line, with appropriate alignment and formatting.
     *
     * @param stringBuilders an array of StringBuilder objects, where each object contains text to be framed in the box
     * @return a StringBuilder containing the combined boxed representation of all input StringBuilders
     * @author Daniele Panza
     */
    public static StringBuilder printSingleBigBox(StringBuilder... stringBuilders) {
        ArrayList<ArrayList<String>> contentToBeBoxed = new ArrayList<>();
        StringBuilder result = new StringBuilder();

        for (StringBuilder stringBuilder : stringBuilders) {
            if (stringBuilder != null && !stringBuilder.isEmpty()) {
                ArrayList<String> lines = toArray(stringBuilder);
                contentToBeBoxed.add(lines);
            }
        }

        int maxArrayLength = findLongestArrayLength(contentToBeBoxed);

        for (ArrayList<String> lines : contentToBeBoxed) {
            if (lines.size() < maxArrayLength) {
                int maxLength = findLongestLine(lines);
                StringBuilder tmpBuilder = new StringBuilder();

                for (int i = 0; i < maxLength; i++) {
                    tmpBuilder.append(SPACE);
                }
                lines.add(tmpBuilder.toString());
            }
        }

        for (int j = 0; j < maxArrayLength; j++) {
            for (int i = 0; i < contentToBeBoxed.size(); i++) {
                result.append(contentToBeBoxed.get(i).get(j));
                result.append(SPACE + SPACE + SPACE);
            }
            result.append(NEWLINE);
        }

        return printSingleBox(result);
    }

    /**
     * Prints a single line within a box-like structure into a StringBuilder. Handles optional first line
     * and last line additions for top and bottom borders of the box respectively.
     *
     * @param stringBuilder the StringBuilder used to store the box's content
     * @param maxLengthLine the length of the longest line in the box for alignment purposes
     * @param lineToPrint   the actual content of the line to be printed inside the box
     * @param firstLine     a boolean indicating whether this line is the first line in the box
     * @param lastLine      a boolean indicating whether this line is the last line in the box
     */
    private static void printSingleBoxRaw(StringBuilder stringBuilder, int maxLengthLine, String lineToPrint, boolean firstLine, boolean lastLine) {
        int remainingPadding = maxLengthLine - lengthNoAnsi(lineToPrint);
        if (firstLine) {

            //If this is the first line, add a horizontal separator of the box
            int totalLength = LEFT_PADDING + RIGHT_PADDING + maxLengthLine + 2;
            for (int i = 0; i < totalLength; i++) {
                if (i == 0) stringBuilder.append(TOP_LEFT_CORNER);
                else if (i == totalLength - 1) stringBuilder.append(TOP_RIGHT_CORNER);
                else stringBuilder.append(SEPARATOR_HORIZ);
            }
            stringBuilder.append(NEWLINE);
        }
        stringBuilder.append(SEPARATOR_VERT);
        addPadding(stringBuilder, LEFT_PADDING);
        stringBuilder.append(lineToPrint);

        //Adds extra space until the line is aligned with the other lines
        addPadding(stringBuilder, remainingPadding);
        addPadding(stringBuilder, RIGHT_PADDING);
        stringBuilder.append(SEPARATOR_VERT);
        stringBuilder.append(NEWLINE);

        if (lastLine) {
            //If this is the last line, add a horizontal separator of the box
            int totalLength = LEFT_PADDING + RIGHT_PADDING + maxLengthLine + 2;
            for (int i = 0; i < totalLength; i++) {
                if (i == 0) stringBuilder.append(BOTTOM_LEFT_CORNER);
                else if (i == totalLength - 1) stringBuilder.append(BOTTOM_RIGHT_CORNER);
                else stringBuilder.append(SEPARATOR_HORIZ);
            }
            stringBuilder.append(NEWLINE);
        }

    }


    private static void addPaddingLines(ArrayList<ArrayList<String>> boxesLines, int maxArrayLength) {
        for (ArrayList<String> lines : boxesLines) {
            for (int i = 0; maxArrayLength - lines.size() > 0; i++) {

                //Hyp: every box got lines of the same length
                lines.add(lines.size() - 1, getPaddingLine(lengthNoAnsi(lines.getFirst())));
            }
        }
    }


    private static String getPaddingLine(int length) {
        StringBuilder paddingLine = new StringBuilder();
        for (int i = 0; i < length; i++) {
            if (i == 0) paddingLine.append(SEPARATOR_VERT);
            else if (i == length - 1) paddingLine.append(SEPARATOR_VERT);
            else paddingLine.append(PADDING_CHAR);

        }
        return paddingLine.toString();
    }


    /**
     * Adds a specified amount of padding to the given StringBuilder using a predefined padding character.
     *
     * @param stringBuilder the StringBuilder to which padding will be added
     * @param padding       the number of padding characters to append
     * @return the updated StringBuilder with the added padding
     */
    private static StringBuilder addPadding(StringBuilder stringBuilder, int padding) {
        for (int i = 0; i < padding; i++) {
            stringBuilder.append(PADDING_CHAR);
        }
        return stringBuilder;
    }

    /**
     * Converts the content of the provided StringBuilder into an ArrayList of strings.
     * Each line in the StringBuilder is treated as a separate string.
     *
     * @param stringBuilder the StringBuilder containing the text to be split into lines
     * @return an ArrayList containing strings where each element corresponds to a line from the input
     */
    private static ArrayList<String> toArray(StringBuilder stringBuilder) {
        String[] strings = stringBuilder.toString().split("\\R");
        return new ArrayList<>(Arrays.asList(strings));

    }

    /**
     * Determines the length of the longest <code>String</code>> in the provided <code>ArrayList</code> of <code>String</code>s.
     *
     * @param lines the <code>ArrayList</code> of <code>String</code>s to be evaluated
     * @return the length of the longest <code>String</code> in the <code>lines</code> argument
     * @author Alessandro Palliccia
     */
    private static int findLongestLine(ArrayList<String> lines) {
        int longestLine = 0;
        for (String line : lines) {
            if (lengthNoAnsi(line) > longestLine) {
                longestLine = lengthNoAnsi(line);
            }
        }
        return longestLine;
    }

    /**
     * Determines the length of the longest <code>ArrayList</code>> in the provided <code>ArrayList</code> of <code>ArrayList</code>s of <code>String</code>s.
     *
     * @param lines the <code>ArrayList</code>  of <code>ArrayList</code>s of <code>String</code>s to be evaluated
     * @return the length of the longest <code>ArrayList</code> in the <code>lines</code> argument
     * @author Alessandro Palliccia
     */
    private static int findLongestArrayLength(ArrayList<ArrayList<String>> lines) {
        int longestLine = 0;
        for (ArrayList<String> line : lines) {
            if (line.size() > longestLine) {
                longestLine = line.size();
            }
        }
        return longestLine;
    }

    /**
     * Calculates and returns the length of the provided string, without any ANSI escape codes.
     *
     * @param string the string to be evaluated, which may contain ANSI escape codes
     * @return the length of the inputted string, without any ANSI escape codes
     */
    private static int lengthNoAnsi(String string) {
        String tmp = string.replaceAll("\\u001B\\[[\\d;]*m", "");
        return tmp.length();
    }
}
