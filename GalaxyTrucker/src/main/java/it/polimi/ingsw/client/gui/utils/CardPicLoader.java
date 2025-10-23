package it.polimi.ingsw.client.gui.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;

public class CardPicLoader {
    private final HashMap<String, String> cardIdToPath = new HashMap<>();


/*================================PUBBLIC METHODS AREA==================================*/
    public void deserialize() {
        ObjectMapper mapper = new ObjectMapper();
        ArrayList<CardIdToPath> cardIdToPathList = null;
        try (InputStream indexReader = getClass().getResourceAsStream("/cardsmappings/idtopath.json"
        ); BufferedReader indexBufferedReader = new BufferedReader(new InputStreamReader(indexReader))) {
            cardIdToPathList = mapper.readValue(indexBufferedReader, new TypeReference<ArrayList<CardIdToPath>>() {
            });

            for (CardIdToPath cardIdToPath : cardIdToPathList) {
                this.cardIdToPath.put(cardIdToPath.getId(), cardIdToPath.getRelativePath());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getCardPath(String id) {
        if (cardIdToPath.isEmpty()) {
            deserialize();
        }
        return cardIdToPath.get(id);
    }

/*================================GETTERS AREA==================================*/
    public HashMap<String, String> getCardIdToPath() {
        return cardIdToPath;
    }
}
