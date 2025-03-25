package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

/**
 * @author Alessandro Palliccia
 */
public class OpenSpaceCard extends Card {
    public OpenSpaceCard(CardLevel level, boolean trial, Command command, String name) {
        super(level,trial, command, name);
    }
}
