package it.polimi.ingsw.model.Player;

import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.utils.MyLock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents the scoreboard for a player
 * This class stores details about credits earned from different sources,
 * bonuses, and penalties.
 */
public class ScoreBoard implements Serializable,DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(ScoreBoard.class);

    private MyLock lock;
    private int creditsFromCards;
    private int creditsFromSelling;
    private int arrivalOrderBonus;
    private int lostComponents;
    private boolean wonCutestShip;
    private boolean earlyLanded;



    /**
     * Constructs a new ScoreBoard.
     */
    public ScoreBoard() {
    }

    public ScoreBoard(MyLock lock){
        this.lock = lock;
    }

    public ScoreBoard clone(){
        synchronized (lock) {
            try {
                ScoreBoard clone = (ScoreBoard) super.clone();
                clone.creditsFromCards = this.creditsFromCards;
                clone.creditsFromSelling = this.creditsFromSelling;
                clone.arrivalOrderBonus = this.arrivalOrderBonus;
                clone.lostComponents = this.lostComponents;
                clone.wonCutestShip = this.wonCutestShip;
                clone.earlyLanded = this.earlyLanded;
                return clone;
            } catch (CloneNotSupportedException e) {
                logger.error("Clone not supported", e);
                throw new RuntimeException("Clone not supported");
            }
        }
    }

    /**
     * Gets the credits earned from cards.
     * @return the number of credits obtained through cards.
     */
    public int getCreditsFromCards() {
        synchronized (lock) {
            return creditsFromCards;
        }
    }

    /**
     * Sets the credits earned from cards during game phases.
     * @param creditsFromCards the number of credits obtained through cards.
     */
    public void setCreditsFromCards(int creditsFromCards) {
        synchronized (lock) {
            this.creditsFromCards = creditsFromCards;
        }
    }

    /**
     * Gets the credits earned from selling goods.
     * @return the number of credits obtained from selling.
     */
    public int getCreditsFromSelling() {
        synchronized (lock) {
            return creditsFromSelling;
        }
    }

    /**
     * Sets the credits earned from selling goods.
     * @param creditsFromSelling the number of credits obtained from selling.
     */
    public void setCreditsFromSelling(int creditsFromSelling) {
        synchronized (lock) {
            this.creditsFromSelling = creditsFromSelling;
        }
    }

    /**
     * Gets the bonus credits awarded based on the arrival order.
     * @return the bonus credits for arrival order.
     */
    public int getArrivalOrderBonus() {
        synchronized (lock) {
            return arrivalOrderBonus;
        }
    }

    /**
     * Sets the bonus credits awarded based on the arrival order.
     * @param arrivalOrderBonus the bonus credits for arrival order.
     */
    public void setArrivalOrderBonus(int arrivalOrderBonus) {
        synchronized (lock) {
            this.arrivalOrderBonus = arrivalOrderBonus;
        }
    }

    /**
     * Gets the number of components lost by the player.
     * @return the count of lost components.
     */
    public int getLostComponents() {
        synchronized (lock) {
            return lostComponents;
        }
    }

    /**
     * Sets the number of components lost by the player.
     * @param lostComponents the count of lost components.
     */
    public void setLostComponents(int lostComponents) {
        synchronized (lock) {
            this.lostComponents = lostComponents;
        }
    }

    /**
     * Checks if the player won the "cutest ship" bonus.
     * @return {@code true} if the player won the "cutest ship" bonus, {@code false} otherwise.
     */
    public boolean isWonCutestShip() {
        synchronized (lock) {
            return wonCutestShip;
        }
    }

    /**
     * Sets whether the player won the "cutest ship" bonus.
     * @param wonCutestShip {@code true} if the player won the bonus, {@code false} otherwise.
     */
    public void setWonCutestShip(boolean wonCutestShip) {
        synchronized (lock) {
            this.wonCutestShip = wonCutestShip;
        }
    }

    /**
     * Checks if the player landed early.
     * @return {@code true} if the player landed early, {@code false} otherwise.
     */
    public boolean isEarlyLanded() {
        synchronized (lock) {
            return earlyLanded;
        }
    }

    /**
     * Sets whether the player landed early.
     * @param earlyLanded {@code true} if the player landed early, {@code false} otherwise.
     */
    public void setEarlyLanded(boolean earlyLanded) {
        synchronized (lock) {
            this.earlyLanded = earlyLanded;
        }
    }
}