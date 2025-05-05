package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;

import java.io.Serializable;
import java.util.*;
import static java.lang.Integer.parseInt;

/**
 * Abstraction that describes cards that have attributes in common
 * @author Alessandro Palliccia
 */
//{"uniqueID": "3", "name" : "Abandoned Ship", "level" : "ONE", "isTrialRunCard": "false", "lostDays": "1", "gainedCredits": "3", "lostCrewMembers": "2", "requiredCrewMembers": "", "lostGoods" : ""}
public abstract class AttributeCards extends Card implements Serializable {
    private Optional<Integer> lostDays;
    private Optional<Integer> gainedCredits;
    private Optional<Integer> lostCrewMembers;
    private Optional<Integer> requiredCannonStrength;
    private Optional<Integer> requiredCrewMembers;
    private Optional<Integer> lostGoods;

    public AttributeCards(){}

    public void setLostDays(Integer lostDays) {
        this.lostDays = Optional.of(lostDays);
    }
    public Optional<Integer> getLostDays() { return lostDays; }

    public void setGainedCredits(Integer gainedCredits) {
        this.gainedCredits = Optional.of(gainedCredits);
    }
    public Optional<Integer> getGainedCredits() {
        return gainedCredits;
    }

    public void setLostCrewMembers(Integer lostCrewMembers) {
        this.lostCrewMembers = Optional.of(lostCrewMembers);
    }
    public Optional<Integer> getLostCrewMembers() {
        return lostCrewMembers;
    }

    public void setRequiredCannonStrength(Integer requiredCannonStrength) {
        this.requiredCannonStrength = Optional.of(requiredCannonStrength);
    }
    public Optional<Integer> getRequiredCannonStrength() {
        return requiredCannonStrength;
    }

    public void setRequiredCrewMembers(Integer requiredCrewMembers) {
        this.requiredCrewMembers = Optional.of(requiredCrewMembers);
    }
    public Optional<Integer> getRequiredCrewMembers() {
        return requiredCrewMembers;
    }

    public void setLostGoods(Integer lostGoods) {
        this.lostGoods = Optional.of(lostGoods);
    }
    public Optional<Integer> getLostGoods() {
        return lostGoods;
    }

    /**
     * This method is used for testing purposes
     * @return String converted value of this
     */
    @Override
    public String toString() {
        return "Card{" +
                "id='" + getUniqueID() + '\'' +
                ", name='" + getName() + '\'' +
                ", level='" + getLevel() + '\'' +
                ", trial=" + isTrialRunCard() +
                ", lostDays=" + lostDays +
                ", gainedCredits=" + gainedCredits +
                ", lostCrewMembers=" + lostCrewMembers +
                ", requiredCannonStrength=" + requiredCannonStrength +
                ", requireCrewMembers=" + requiredCrewMembers +
                ", lostGoods=" + lostGoods +
                '}';
    }

    abstract public void accept(CardVisitor visitor);

    public abstract void accept(AttributeExtractorVisitor attributeExtractorVisitor);

}
