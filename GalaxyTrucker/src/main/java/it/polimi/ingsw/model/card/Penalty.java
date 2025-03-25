package it.polimi.ingsw.model.card;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class Penalty { //da rendere più polimorfica con un'interfaccia, creare metodo "apply(giocatore)", poi
                      //ogni classe che implementa l'interfaccia ridefinisce il metodo "apply"
   private PenaltyType type;
   private Optional<Integer> lostItems;
   private Optional<Integer> numOfShots;
   private ArrayList<CannonFire> shotsList;
   public Penalty(PenaltyType type, Optional<Integer> lostItems, Optional<Integer> numOfShots,
                  ArrayList<CannonFire> shotsList){
       this.type = type;
       this.lostItems = lostItems;
       this.numOfShots = numOfShots;
       this.shotsList = shotsList;
   }

    public PenaltyType getType() {
        return type;
    }
    public Optional<Integer> getLostItems(){
       return lostItems;
    }
    public Optional<Integer> getNumOfShots(){
       return numOfShots;
    }
    public ArrayList<CannonFire> getShotsList(){
       return shotsList;
    }

}
