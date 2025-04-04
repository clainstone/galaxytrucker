package it.polimi.ingsw.model.card;

import java.util.ArrayList;
import java.util.Optional;

import static java.lang.Integer.parseInt;
import static java.lang.Integer.valueOf;

/**
 * @author Alessandro Palliccia
 */
public class Penalty { //da rendere più polimorfica con un'interfaccia, creare metodo "apply(giocatore)", poi
                      //ogni classe che implementa l'interfaccia ridefinisce il metodo "apply"
   private PenaltyType type;
   private Optional<Integer> lostItems;
   private Optional<Integer> numOfShots;
   private ArrayList<CannonFire> shotsList;
   /*public Penalty(PenaltyType type, Optional<Integer> lostItems, Optional<Integer> numOfShots,
                  ArrayList<CannonFire> shotsList){
       this.type = type;
       this.lostItems = lostItems;
       this.numOfShots = numOfShots;
       this.shotsList = shotsList;
   }*/

    public PenaltyType getType() {
        return type;
    }
    public void setType(String type) {
       this.type = PenaltyType.valueOf(type);
    }
    public Optional<Integer> getLostItems(){
       return lostItems;
    }
    public void setLostItems(String lostItems) {
       this.lostItems = Optional.of(parseInt(lostItems));
    }
    public Optional<Integer> getNumOfShots(){
       return numOfShots;
    }
    public void setNumOfShots(String numOfShots) {
       this.numOfShots = Optional.of(valueOf(numOfShots));
    }
    public ArrayList<CannonFire> getShotsList(){
       return shotsList;
    }
    public void setShotsList(ArrayList<CannonFire> shotsList){
       this.shotsList = shotsList;
    }

}
