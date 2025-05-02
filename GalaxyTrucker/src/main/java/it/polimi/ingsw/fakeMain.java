package it.polimi.ingsw;

public class fakeMain {

public static void main(String[] args) {
    System.out.println("\033[31mCIAO\033[0m");
    int[] surrogates = {0xD83D, 0xDC7D};
    String alienEmojiString = new String(surrogates, 0, surrogates.length);
    System.out.println(alienEmojiString);
    int[] surrogates1 = {0x1F607};
    alienEmojiString = new String(surrogates1, 0, surrogates1.length);
    System.out.println(alienEmojiString);
    System.out.println("\uD83D\uDD0B");
}}
