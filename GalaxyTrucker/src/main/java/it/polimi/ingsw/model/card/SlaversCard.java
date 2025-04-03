package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;
import it.polimi.ingsw.model.others.Goods;

import java.util.List;
import java.util.Optional;

/**Represents the slavers Card
 * @author Alessandro Palliccia
 */
public class SlaversCard extends AttributeCards {
    public SlaversCard(CardLevel level, boolean trial,  String name, Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                       Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                       Optional<Integer> lostGoods, String id) {
        super(level, trial,  name,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods, id);
    }
}
