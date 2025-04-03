package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

import java.util.*;

/**
 * Abstraction that describes cards that have attributes in common
 * @author Alessandro Palliccia
 */


public abstract class AttributeCards extends Card{
    private Optional<Integer> lostDays;
    private Optional<Integer> gainedCredits;
    private Optional<Integer> lostCrewMembers;
    private Optional<Integer> requiredCannonStrength;
    private Optional<Integer> requireCrewMembers;
    private Optional<Integer> lostGoods;

    public AttributeCards(CardLevel level, boolean trial,  String name,Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                          Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                          Optional<Integer> lostGoods, String id) {
        super(level, trial, name, id);
        this.lostDays = lostDays;
        this.gainedCredits = gainedCredits;
        this.lostCrewMembers = lostCrewMembers;
        this.requiredCannonStrength = requiredCannonStrength;
        this.requireCrewMembers = requireCrewMembers;
        this.lostGoods = lostGoods;
    }

    public Optional<Integer> getLostDays() {
        return lostDays;
    }
    public Optional<Integer> getGainedCredits() {
        return gainedCredits;
    }
    public Optional<Integer> getLostCrewMembers() {
        return lostCrewMembers;
    }
    public Optional<Integer> getRequiredCannonStrength() {
        return requiredCannonStrength;
    }
    public Optional<Integer> getRequireCrewMembers() {
        return requireCrewMembers;
    }
    public Optional<Integer> getLostGoods() {
        return lostGoods;
    }

}
