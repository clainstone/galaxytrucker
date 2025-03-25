package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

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
    public CombatZoneCard(CardLevel level, boolean trial, Command command, String name,
                          Criterion firstCriterion, Criterion secondCriterion, Criterion thirdCriterion,
                          Penalty firstPenalty, Penalty secondPenalty, Penalty thirdPenalty) {
        super(level, trial, command, name);
        this.firstCriterion = firstCriterion;
        this.secondCriterion = secondCriterion;
        this.thirdCriterion = thirdCriterion;
        this.firstPenalty = firstPenalty;
        this.secondPenalty = secondPenalty;
        this.thirdPenalty = thirdPenalty;
    }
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
}
