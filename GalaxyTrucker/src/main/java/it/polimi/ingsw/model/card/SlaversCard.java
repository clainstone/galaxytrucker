package it.polimi.ingsw.model.card;


import it.polimi.ingsw.visitor.CardVisitor;

/**Represents the slavers Card
 * @author Alessandro Palliccia
 */
public class SlaversCard extends AttributeCards {
    /*public SlaversCard(String id, String name,CardLevel level, boolean trial, Integer lostDays, Integer gainedCredits, Integer lostCrewMembers,
                       Integer requiredCannonStrength, Integer requireCrewMembers,
                       Integer lostGoods) {
        super(id, name,level, trial,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
    }*/
    public SlaversCard() {}

    @Override
    public void accept(CardVisitor cardVisitor){
        cardVisitor.visit(this);
    }
}
