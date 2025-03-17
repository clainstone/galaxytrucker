package it.polimi.ingsw.model.others;

/**
 * Bank class, it is used to instantiate correctly Goods and CrewMember classes.
 * @author Daniele Panza
*/
public class Bank {
    private final Game game;

    /**
     * Class constructor.
     * The currentGame argument needs to not be null in order to have a functioning
     * @param currentGame current match
     */
    public Bank(Game currentGame) {
        this.game = currentGame;
    }

    /**
     * Instantiates a human CrewMember.
     * @return the instantiated CrewMember
     */
    public CrewMember getHumanCrewMember() {
        return new CrewMember(FALSE);
    }

    /**
     * Instantiates an Alien CrewMember.
     * @param color desired color of the Alien
     * @return the instantiated Alien
     */
    public Alien getAlien(AlienColor color) {
        return new Alien(TRUE, color);
    }

    /**
     * Instantiates a Goods object.
     * @param type desired color of the Goods
     * @return the instantiated Goods
     */
    public Goods getGoods(GoodsColor type) {
        return new Goods(type);
    }
}
