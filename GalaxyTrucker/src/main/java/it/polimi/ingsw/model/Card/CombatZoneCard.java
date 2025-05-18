package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.CombatZoneCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;

/**
 * @author Alessandro Palliccia
 */
public class CombatZoneCard extends Card implements Serializable {
    private Criterion firstCriterion;
    private Criterion secondCriterion;
    private Criterion thirdCriterion;
    private Penalty firstPenalty;
    private Penalty secondPenalty;
    private Penalty thirdPenalty;

    public CombatZoneCard() {}

    public Criterion getFirstCriterion() {
        return firstCriterion;
    }
    public void setFirstCriterion(Criterion firstCriterion) {
        this.firstCriterion = firstCriterion;
    }

    public Criterion getSecondCriterion() {
        return secondCriterion;
    }
    public void setSecondCriterion(Criterion secondCriterion) {
        this.secondCriterion = secondCriterion;
    }

    public Criterion getThirdCriterion() {
        return thirdCriterion;
    }
    public void setThirdCriterion(Criterion thirdCriterion) {
        this.thirdCriterion = thirdCriterion;
    }

    public Penalty getFirstPenalty() {
        return firstPenalty;
    }
    public void setFirstPenalty(Penalty firstPenalty) {
        this.firstPenalty = firstPenalty;
    }

    public Penalty getSecondPenalty() {
        return secondPenalty;
    }
    public void setSecondPenalty(Penalty secondPenalty) {
        this.secondPenalty = secondPenalty;
    }

    public Penalty getThirdPenalty() {
        return thirdPenalty;
    }
    public void setThirdPenalty(Penalty thirdPenalty) {
        this.thirdPenalty = thirdPenalty;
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
        CombatZoneCardDTO dto = new CombatZoneCardDTO();
        dto.setFirstCriterion(firstCriterion);
        dto.setSecondCriterion(secondCriterion);
        dto.setThirdCriterion(thirdCriterion);
        dto.setFirstPenalty(firstPenalty.toDTO());
        dto.setSecondPenalty(secondPenalty.toDTO());
        dto.setThirdPenalty(thirdPenalty.toDTO());
        super.toDTO(dto);
        return dto;
    }
}

