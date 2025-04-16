package it.polimi.ingsw.model.card;

import it.polimi.ingsw.visitor.CardVisitor;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class PiratesCard extends AttributeCards{
    private ArrayList<CannonFire> shotsList;

    public PiratesCard() {}

    public ArrayList<CannonFire> getShotsList(){
        return shotsList;
    }
    public void setShotsList(ArrayList<CannonFire> shotsList){
        this.shotsList = shotsList;
    }
    public int getNumOfShots(){
        return shotsList.size();
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
