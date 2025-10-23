package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.PiratesCardDTO;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class PiratesCard extends AttributeCards {
    private ArrayList<CannonFire> shotsList;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Empty Class constructor.
     */
    public PiratesCard() {
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter of ShotsList.
     *
     * @return shotsList
     */
    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

    /**
     * getter of NumOfShots
     *
     * @return
     */
    public int getNumOfShots() {
        return shotsList.size();
    }

//*================================SETTERS AREA==================================*/
    /**
     * setter of ShotsList.
     *
     * @param shotsList
     */
    public void setShotsList(ArrayList<CannonFire> shotsList) {
        this.shotsList = shotsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * accept method for the visitor pattern for the cardVisitor.
     *
     * @param cardVisitor
     */
    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the attributeExtractorVisitor.
     *
     * @param attributeExtractorVisitor
     */
    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor) {
        attributeExtractorVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }

    /**
     * gettr of DTO. it also sets the ShotsList.
     *
     * @return dto
     */
    public CardDTO getDTO() {
        PiratesCardDTO dto = new PiratesCardDTO();
        dto.setShotsList(shotsList);
        super.populateDTO(dto);
        return dto;
    }

}
