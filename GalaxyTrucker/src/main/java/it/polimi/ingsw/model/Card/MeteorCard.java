package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.MeteorCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */

public class MeteorCard extends Card implements Serializable {
    private ArrayList<Meteor> meteorsList;

    public MeteorCard() {}

    public void setMeteorsList(ArrayList<Meteor> meteorsList) {
        this.meteorsList = meteorsList;
    }
    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }

    public int getNumOfMeteors() {
        return meteorsList.size();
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


    public CardDTO toDTO(){
        MeteorCardDTO dto = new MeteorCardDTO();
        dto.setMeteorsList(meteorsList);
        super.toDTO(dto);
        return dto;
    }
}
