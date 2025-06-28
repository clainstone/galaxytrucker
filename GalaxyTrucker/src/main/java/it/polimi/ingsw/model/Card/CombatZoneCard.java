package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.CombatZoneCardDTO;
import it.polimi.ingsw.client.tui.PrintVisitor;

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

    /**
     * empty class constructor
     */
    public CombatZoneCard() {}

    /**
     *  getter of the first Criterion.
     * @return firstCriterion
     */
    public Criterion getFirstCriterion() {
        return firstCriterion;
    }

    /**
     * setter of the first Criterion.
     * @param firstCriterion
     */
    public void setFirstCriterion(Criterion firstCriterion) {
        this.firstCriterion = firstCriterion;
    }

    /**
     * getter of the second Criterion.
     * @return secondCriterion
     */
    public Criterion getSecondCriterion() {
        return secondCriterion;
    }

    /**
     * setter of the second Criterion.
     * @param secondCriterion
     */
    public void setSecondCriterion(Criterion secondCriterion) {
        this.secondCriterion = secondCriterion;
    }

    /**
     * getter of the third Criterion.
     * @return
     */
    public Criterion getThirdCriterion() {
        return thirdCriterion;
    }

    /**
     * setter of the thirdCriterion
     * @param thirdCriterion
     */
    public void setThirdCriterion(Criterion thirdCriterion) {
        this.thirdCriterion = thirdCriterion;
    }

    /**
     * getter of the first penality
     * @return firstpenalty
     */
    public Penalty getFirstPenalty() {
        return firstPenalty;
    }

    /**
     * setter of the first penalty
     * @param firstPenalty
     */
    public void setFirstPenalty(Penalty firstPenalty) {
        this.firstPenalty = firstPenalty;
    }

    /**
     * getter of the second penalty
     * @return
     */
    public Penalty getSecondPenalty() {
        return secondPenalty;
    }

    /**
     * stter of the second penalty
     * @param secondPenalty
     */
    public void setSecondPenalty(Penalty secondPenalty) {
        this.secondPenalty = secondPenalty;
    }

    /**
     * getter of the third penalty
     * @return
     */
    public Penalty getThirdPenalty() {
        return thirdPenalty;
    }

    /**
     * setter of the third penalty
     * @param thirdPenalty
     */
    public void setThirdPenalty(Penalty thirdPenalty) {
        this.thirdPenalty = thirdPenalty;
    }

    /**
     * accept method for the visitor pattern for the CardVisitor
     * @param cardVisitor
     */
    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the attributeExtractorVisitor
     * @param attributeExtractorVisitor
     */
    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor){
        attributeExtractorVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor){
        printVisitor.visit(this);
    }

    /**
     * getter of the combatzonecardDTO after setting the penalties and the decks.
     * @return dto
     */
    public CardDTO getDTO(){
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

