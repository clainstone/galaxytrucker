package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.CombatZoneCardDTO;

/**
 * @author Alessandro Palliccia
 */
public class CombatZoneCard extends Card {
    private Criterion firstCriterion;
    private Criterion secondCriterion;
    private Criterion thirdCriterion;
    private Penalty firstPenalty;
    private Penalty secondPenalty;
    private Penalty thirdPenalty;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * empty class constructor
     */
    public CombatZoneCard() {
    }


/*================================GETTERS AREA==================================*/
    public Criterion getFirstCriterion() {
        return firstCriterion;
    }

    public Criterion getSecondCriterion() {
        return secondCriterion;
    }

    public Criterion getThirdCriterion() {
        return thirdCriterion;
    }

    public Penalty getFirstPenalty() {
        return firstPenalty;
    }

    public Penalty getSecondPenalty() {
        return secondPenalty;
    }

    public Penalty getThirdPenalty() {
        return thirdPenalty;
    }

//*================================SETTERS AREA==================================*/
    public void setFirstCriterion(Criterion firstCriterion) {
        this.firstCriterion = firstCriterion;
    }

    public void setSecondCriterion(Criterion secondCriterion) {
        this.secondCriterion = secondCriterion;
    }

    public void setThirdCriterion(Criterion thirdCriterion) {
        this.thirdCriterion = thirdCriterion;
    }

    public void setFirstPenalty(Penalty firstPenalty) {
        this.firstPenalty = firstPenalty;
    }

    public void setSecondPenalty(Penalty secondPenalty) {
        this.secondPenalty = secondPenalty;
    }

    public void setThirdPenalty(Penalty thirdPenalty) {
        this.thirdPenalty = thirdPenalty;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * accept method for the visitor pattern for the CardVisitor
     *
     * @param cardVisitor
     */
    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the attributeExtractorVisitor
     *
     * @param attributeExtractorVisitor
     */
    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor) {
        attributeExtractorVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }

    /**
     * getter of the combatzonecardDTO after setting the penalties and the decks.
     *
     * @return dto
     */
    public CardDTO getDTO() {
        CombatZoneCardDTO dto = new CombatZoneCardDTO();
        dto.setFirstCriterion(firstCriterion);
        dto.setSecondCriterion(secondCriterion);
        dto.setThirdCriterion(thirdCriterion);
        dto.setFirstPenalty(firstPenalty.getDTO());
        dto.setSecondPenalty(secondPenalty.getDTO());
        dto.setThirdPenalty(thirdPenalty.getDTO());
        super.populateDTO(dto);
        return dto;
    }
}

