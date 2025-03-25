package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

/**
 * @author Alessandro Palliccia
 */
public class EpidemicCard extends Card {
    public EpidemicCard(CardLevel level, boolean trial, Command command, String name) {
        super(level,trial, command, name);
    }
}
