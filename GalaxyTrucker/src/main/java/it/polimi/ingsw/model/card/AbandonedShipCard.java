package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedShipCard extends AttributeCards{
    public AbandonedShipCard(CardLevel level, boolean trial, Command command, String name, Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                             Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                             Optional<Integer> lostGoods) {
        super(level, trial, command, name,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
    }
}
