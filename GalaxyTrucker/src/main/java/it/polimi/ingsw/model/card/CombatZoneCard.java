package it.polimi.ingsw.model.card;

import it.polimi.ingsw.visitor.CardVisitor;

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
    /*public CombatZoneCard(String id, String name, CardLevel level, boolean trial,
                          Criterion firstCriterion, Criterion secondCriterion, Criterion thirdCriterion,
                          Penalty firstPenalty, Penalty secondPenalty, Penalty thirdPenalty) {
        super(id, name, level, trial);
        this.firstCriterion = firstCriterion;
        this.secondCriterion = secondCriterion;
        this.thirdCriterion = thirdCriterion;
        this.firstPenalty = firstPenalty;
        this.secondPenalty = secondPenalty;
        this.thirdPenalty = thirdPenalty;
    }*/
    public Criterion getFirstCriterion() {
        return firstCriterion;
    }
    public void setFirstCriterion(String firstCriterion) {
        this.firstCriterion = Criterion.valueOf(firstCriterion);
    }
    public Criterion getSecondCriterion() {
        return secondCriterion;
    }
    public void setSecondCriterion(String secondCriterion) {
        this.secondCriterion = Criterion.valueOf(secondCriterion);
    }
    public Criterion getThirdCriterion() {
        return thirdCriterion;
    }
    public void setThirdCriterion(String thirdCriterion) {
        this.thirdCriterion = Criterion.valueOf(thirdCriterion);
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
    public void accept(CardVisitor cardVisitor){
        cardVisitor.visit(this);
    }
}
