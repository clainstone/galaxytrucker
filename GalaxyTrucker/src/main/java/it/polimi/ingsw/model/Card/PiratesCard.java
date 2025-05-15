package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class PiratesCard extends AttributeCards implements Serializable {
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

    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor){
        attributeExtractorVisitor.visit(this);
    }

    @Override
    public void accept(PrintVisitor printVisitor){
        printVisitor.visit(this);
    }

}
