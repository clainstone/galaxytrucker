package it.polimi.ingsw;

import it.polimi.ingsw.client.gui.utils.CardPicLoader;

import java.util.HashMap;

public class fakeMain {

    public static void main(String[] args) {

        CardPicLoader cardPicLoader = new CardPicLoader();
        cardPicLoader.deserialize();
        HashMap<String,String> pathMap = cardPicLoader.getCardIdToPath();
        for(String s : pathMap.keySet()){
            System.out.println(s + " " + pathMap.get(s));
        }



    }
}
