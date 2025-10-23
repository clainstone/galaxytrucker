package it.polimi.ingsw.client.tui;

import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.components.*;

import java.util.ArrayList;

/**
 * Defines visit methods used for the Visitor Design Pattern.
 * All the visit methods implemented in this class produce an <code>ArrayList</code> of <code>String</code>,
 * containing the information to be printed about the card or component visited.
 * In order to get this <code>ArrayList</code>, it is just needed to call {@link #getAttributes()}.
 *
 * @author Daniele Panza
 */
public class PrintVisitor {

    private final ArrayList<String> PLANETS;
    //ANSI colors area
    private final String RED = "\u001B[31m";
    private final String GREEN = "\u001B[32m";
    private final String YELLOW = "\u001B[33m";
    private final String BLUE = "\u001B[34m";
    private final String PURPLE = "\u001B[35m";
    private final String CYAN = "\u001B[36m";
    private final String WHITE = "\u001B[37m";
    private final String RESET = "\u001B[0m";
    private final String YELLOW_CRATE = YELLOW + "[]" + RESET;
    private final String BLUE_CRATE = BLUE + "[]" + RESET;
    private final String RED_CRATE = RED + "[]" + RESET;
    private final String GREEN_CRATE = GREEN + "[]" + RESET;
    private final String PLANET1 = "o";
    private final String PLANET2 = "O";
    private final String PLANET3 = "0";
    private final String PLANET4 = "*";
    private final String SMALL_FIRE = " s";
    private final String BIG_FIRE = " S";
    private final String SMALL_METEOR = " m";
    private final String BIG_METEOR = " M";
    private final String ALIEN = " A";
    private final String ASTRONAUT = " H";
    /**
     * The <code>ArrayList</code> containing the information about the card or component visited.
     */
    private ArrayList<String> attributes;
    /**
     * The <code>StringBuilder</code> used during the visits.
     */
    private StringBuilder attributesBuilder;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     */
    public PrintVisitor() {
        attributes = new ArrayList<>();
        attributesBuilder = new StringBuilder();
        PLANETS = new ArrayList<>();
        PLANETS.add(PLANET1);
        PLANETS.add(PLANET2);
        PLANETS.add(PLANET3);
        PLANETS.add(PLANET4);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Visits the provided {@link AbandonedShipCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(AbandonedShipCard card) {
        //prima svuoto attributes
        attributes.clear();

        //costruisco i contenuti essenziali delle varie righe
        attributesBuilder.append("ABANDONED SHIP");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost travel days: ");
        attributesBuilder.append(card.getLostDays().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost crewmembers: ");
        attributesBuilder.append(card.getLostCrewMembers().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Available credits: ");
        attributesBuilder.append(card.getGainedCredits().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link AbandonedStationCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(AbandonedStationCard card) {
        attributes.clear();

        attributesBuilder.append("ABANDONED STATION");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost travel days: ");
        attributesBuilder.append(card.getLostDays().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Crewmembers required: ");
        attributesBuilder.append(card.getRequiredCrewMembers().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Available goods: ");
        for (Goods goods : card.getGoodsList()) {
            switch (goods.getColor()) {
                case RED:
                    attributesBuilder.append(RED_CRATE);
                    break;
                case YELLOW:
                    attributesBuilder.append(YELLOW_CRATE);
                    break;
                case BLUE:
                    attributesBuilder.append(BLUE_CRATE);
                    break;
                case GREEN:
                    attributesBuilder.append(GREEN_CRATE);
                    break;
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link CombatZoneCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(CombatZoneCard card) {
        attributes.clear();

        attributesBuilder.append("COMBAT ZONE");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("First criterion: ");
        switch (card.getFirstCriterion()) {
            case CREW:
                attributesBuilder.append("fewest crewmembers");
                break;
            case FIREPOWER:
                attributesBuilder.append("lowest firepower");
                break;
            case ENGINEPOWER:
                attributesBuilder.append("lowest enginepower");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("First penalty: ");
        Penalty firstPenalty = card.getFirstPenalty();
        switch (firstPenalty.getType()) {
            case CREW:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " crewmembers lost");
                break;
            case DAYS:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " travel days lost");
                break;
            case SHOTS:
                attributesBuilder.append(firstPenalty.getShotsList().size() + " shots incoming");
                break;
            case GOODS:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " goods lost");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if (firstPenalty.getType() == PenaltyType.SHOTS) {
            ArrayList<CannonFire> shotsList = firstPenalty.getShotsList();
            for (int i = 0; i < shotsList.size(); i++) {
                CannonFire currentShot = shotsList.get(i);
                switch (currentShot.getDirection()) {
                    case TOP:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.TOP) {
                            attributesBuilder.append("Top:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.TOP) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case BOTTOM:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.BOTTOM) {
                            attributesBuilder.append("Bottom:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.BOTTOM) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case LEFT:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.LEFT) {
                            attributesBuilder.append("Left:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.LEFT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case RIGHT:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.RIGHT) {
                            attributesBuilder.append("Right:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.RIGHT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                }
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Second criterion: ");
        switch (card.getSecondCriterion()) {
            case CREW:
                attributesBuilder.append("fewest crewmembers");
                break;
            case FIREPOWER:
                attributesBuilder.append("lowest firepower");
                break;
            case ENGINEPOWER:
                attributesBuilder.append("lowest enginepower");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Second penalty: ");
        Penalty secondPenalty = card.getSecondPenalty();
        switch (secondPenalty.getType()) {
            case CREW:
                attributesBuilder.append(secondPenalty.getLostItems().get() + " crewmembers lost");
                break;
            case DAYS:
                attributesBuilder.append(secondPenalty.getLostItems().get() + " travel days lost");
                break;
            case SHOTS:
                attributesBuilder.append(secondPenalty.getShotsList().size() + " shots incoming");
                break;
            case GOODS:
                attributesBuilder.append(secondPenalty.getLostItems().get() + " goods lost");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if (secondPenalty.getType() == PenaltyType.SHOTS) {
            ArrayList<CannonFire> shotsList = secondPenalty.getShotsList();
            for (int i = 0; i < shotsList.size(); i++) {
                CannonFire currentShot = shotsList.get(i);
                switch (currentShot.getDirection()) {
                    case TOP:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.TOP) {
                            attributesBuilder.append("Top:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.TOP) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case BOTTOM:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.BOTTOM) {
                            attributesBuilder.append("Bottom:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.BOTTOM) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case LEFT:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.LEFT) {
                            attributesBuilder.append("Left:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.LEFT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case RIGHT:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.RIGHT) {
                            attributesBuilder.append("Right:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.RIGHT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                }
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Third criterion: ");
        switch (card.getThirdCriterion()) {
            case CREW:
                attributesBuilder.append("fewest crewmembers");
                break;
            case FIREPOWER:
                attributesBuilder.append("lowest firepower");
                break;
            case ENGINEPOWER:
                attributesBuilder.append("lowest enginepower");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Third penalty: ");
        Penalty thirdPenalty = card.getThirdPenalty();
        switch (thirdPenalty.getType()) {
            case CREW:
                attributesBuilder.append(thirdPenalty.getLostItems().get() + " crewmembers lost");
                break;
            case DAYS:
                attributesBuilder.append(thirdPenalty.getLostItems().get() + " travel days lost");
                break;
            case SHOTS:
                attributesBuilder.append(thirdPenalty.getShotsList().size() + " shots incoming");
                break;
            case GOODS:
                attributesBuilder.append(thirdPenalty.getLostItems().get() + " goods lost");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if (thirdPenalty.getType() == PenaltyType.SHOTS) {
            ArrayList<CannonFire> shotsList = thirdPenalty.getShotsList();
            for (int i = 0; i < shotsList.size(); i++) {
                CannonFire currentShot = shotsList.get(i);
                switch (currentShot.getDirection()) {
                    case TOP:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.TOP) {
                            attributesBuilder.append("Top:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.TOP) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case BOTTOM:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.BOTTOM) {
                            attributesBuilder.append("Bottom:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.BOTTOM) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case LEFT:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.LEFT) {
                            attributesBuilder.append("Left:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.LEFT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case RIGHT:
                        if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.RIGHT) {
                            attributesBuilder.append("Right:");
                        }
                        if (currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.RIGHT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                }
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link EpidemicCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(EpidemicCard card) {
        attributes.clear();

        attributesBuilder.append("EPIDEMIC");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link MeteorCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(MeteorCard card) {
        attributes.clear();

        attributesBuilder.append("METEOR SWARM");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        ArrayList<Meteor> meteorList = card.getMeteorsList();
        for (int i = 0; i < meteorList.size(); i++) {
            Meteor currentMeteor = meteorList.get(i);
            switch (currentMeteor.getMeteorDirection()) {
                case TOP:
                    if (i == 0 || meteorList.get(i - 1).getMeteorDirection() != Direction.TOP) {
                        attributesBuilder.append("Top:");
                    }
                    if (currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_METEOR);
                    } else {
                        attributesBuilder.append(BIG_METEOR);
                    }
                    if (i != (meteorList.size() - 1) && meteorList.get(i + 1).getMeteorDirection() != Direction.TOP) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case BOTTOM:
                    if (i == 0 || meteorList.get(i - 1).getMeteorDirection() != Direction.BOTTOM) {
                        attributesBuilder.append("Bottom:");
                    }
                    if (currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_METEOR);
                    } else {
                        attributesBuilder.append(BIG_METEOR);
                    }
                    if (i != (meteorList.size() - 1) && meteorList.get(i + 1).getMeteorDirection() != Direction.BOTTOM) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case LEFT:
                    if (i == 0 || meteorList.get(i - 1).getMeteorDirection() != Direction.LEFT) {
                        attributesBuilder.append("Left:");
                    }
                    if (currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_METEOR);
                    } else {
                        attributesBuilder.append(BIG_METEOR);
                    }
                    if (i != (meteorList.size() - 1) && meteorList.get(i + 1).getMeteorDirection() != Direction.LEFT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case RIGHT:
                    if (i == 0 || meteorList.get(i - 1).getMeteorDirection() != Direction.RIGHT) {
                        attributesBuilder.append("Right:");
                    }
                    if (currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_METEOR);
                    } else {
                        attributesBuilder.append(BIG_METEOR);
                    }
                    if (i != (meteorList.size() - 1) && meteorList.get(i + 1).getMeteorDirection() != Direction.RIGHT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link OpenSpaceCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(OpenSpaceCard card) {
        attributes.clear();

        attributesBuilder.append("OPEN SPACE");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link PiratesCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(PiratesCard card) {
        attributes.clear();

        attributesBuilder.append("PIRATES");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost travel days: ");
        attributesBuilder.append(card.getLostDays().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Cannon strength required: ");
        attributesBuilder.append(card.getRequiredCannonStrength().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Incoming shots:");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        ArrayList<CannonFire> shotsList = card.getShotsList();
        for (int i = 0; i < shotsList.size(); i++) {
            CannonFire currentShot = shotsList.get(i);
            switch (currentShot.getDirection()) {
                case TOP:
                    if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.TOP) {
                        attributesBuilder.append("Top:");
                    }
                    if (currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.TOP) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case BOTTOM:
                    if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.BOTTOM) {
                        attributesBuilder.append("Bottom:");
                    }
                    if (currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.BOTTOM) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case LEFT:
                    if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.LEFT) {
                        attributesBuilder.append("Left:");
                    }
                    if (currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.LEFT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case RIGHT:
                    if (i == 0 || shotsList.get(i - 1).getDirection() != Direction.RIGHT) {
                        attributesBuilder.append("Right:");
                    }
                    if (currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if (i != (shotsList.size() - 1) && shotsList.get(i + 1).getDirection() != Direction.RIGHT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Available credits: ");
        attributesBuilder.append(card.getGainedCredits().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link PlanetCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(PlanetCard card) {
        attributes.clear();

        attributesBuilder.append("PLANETS");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost travel days: ");
        attributesBuilder.append(card.getLostDays().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        ArrayList<Planet> planetList = card.getPlanets();
        for (int i = 0; i < planetList.size(); i++) {
            Planet planet = planetList.get(i);
            attributesBuilder.append(PLANETS.get(i) + ": ");
            for (Goods goods : planet.getGoodsList()) {
                switch (goods.getColor()) {
                    case RED:
                        attributesBuilder.append(RED_CRATE);
                        break;
                    case YELLOW:
                        attributesBuilder.append(YELLOW_CRATE);
                        break;
                    case BLUE:
                        attributesBuilder.append(BLUE_CRATE);
                        break;
                    case GREEN:
                        attributesBuilder.append(GREEN_CRATE);
                        break;
                }
            }
            attributes.add(attributesBuilder.toString());
            attributesBuilder.setLength(0);
        }
    }

    /**
     * Visits the provided {@link SabotageCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(SabotageCard card) {
        attributes.clear();

        attributesBuilder.append("SABOTAGE");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link SlaversCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(SlaversCard card) {
        attributes.clear();

        attributesBuilder.append("SLAVERS");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost travel days: ");
        attributesBuilder.append(card.getLostDays().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Cannon strength required: ");
        attributesBuilder.append(card.getRequiredCannonStrength().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost crewmembers: ");
        attributesBuilder.append(card.getLostCrewMembers().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Available credits: ");
        attributesBuilder.append(card.getGainedCredits().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link StardustCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(StardustCard card) {
        attributes.clear();

        attributesBuilder.append("STARDUST");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link SmugglersCard}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the card.
     *
     * @param card the card to be visited
     */
    public void visit(SmugglersCard card) {
        attributes.clear();

        attributesBuilder.append("SMUGGLERS");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost travel days: ");
        attributesBuilder.append(card.getLostDays().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Cannon strength required: ");
        attributesBuilder.append(card.getRequiredCannonStrength().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Lost goods: ");
        attributesBuilder.append(card.getLostGoods().get());
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("Available goods: ");
        for (Goods goods : card.getGoodsList()) {
            switch (goods.getColor()) {
                case RED:
                    attributesBuilder.append(RED_CRATE);
                    break;
                case YELLOW:
                    attributesBuilder.append(YELLOW_CRATE);
                    break;
                case BLUE:
                    attributesBuilder.append(BLUE_CRATE);
                    break;
                case GREEN:
                    attributesBuilder.append(GREEN_CRATE);
                    break;
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link Cabin}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(Cabin shipComponent) {
        attributes.clear();

        attributesBuilder.append(WHITE + "CABIN" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if (!shipComponent.isEmpty()) {
            if (shipComponent.getNumOfHumans() != 0) {
                for (int i = 0; i < shipComponent.getNumOfHumans(); i++) {
                    attributesBuilder.append(ASTRONAUT);
                }
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);
            } else {
                Alien alien = (Alien) shipComponent.getCrewMembers().getFirst();
                switch (alien.getColor()) {
                    case PURPLE:
                        attributesBuilder.append(PURPLE + ALIEN + RESET);
                        break;
                    case BROWN:
                        attributesBuilder.append(YELLOW + ALIEN + RESET);
                        break;
                }
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);
            }
        }
    }

    /**
     * Visits the provided {@link AlienModule}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(AlienModule shipComponent) {
        attributes.clear();

        switch (shipComponent.getColor()) {
            case PURPLE:
                attributesBuilder.append(PURPLE + "PURPLE" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);

                attributesBuilder.append(PURPLE + "LIFE SUPPORT" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);

                attributesBuilder.append(PURPLE + "SYSTEM" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);
                break;
            case BROWN:
                attributesBuilder.append(YELLOW + "BROWN" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);

                attributesBuilder.append(YELLOW + "LIFE SUPPORT" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);

                attributesBuilder.append(YELLOW + "SYSTEM" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);
                break;
        }
    }

    /**
     * Visits the provided {@link Battery}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(Battery shipComponent) {
        attributes.clear();

        attributesBuilder.append(GREEN + "BATTERY" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append(GREEN + "COMPONENT" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        //DA DECIDERE SE TENERE:
        attributesBuilder.append(shipComponent.getCurrentCharge() + "/" + shipComponent.getMaxCharge() + " charges");

        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link Cannon}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(Cannon shipComponent) {
        attributes.clear();

        if (shipComponent.isDouble()) {
            attributesBuilder.append(PURPLE + "DOUBLE CANNON" + RESET);
        } else {
            attributesBuilder.append(PURPLE + "CANNON" + RESET);
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link CargoBay}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(CargoBay shipComponent) {
        attributes.clear();

        switch (shipComponent.getCargoHoldType()) {
            case NORMAL:
                attributesBuilder.append(CYAN + "CARGO HOLD" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);
                break;
            case SPECIAL:
                attributesBuilder.append(RED + "SPECIAL" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);

                attributesBuilder.append(RED + "CARGO HOLD" + RESET);
                attributes.add(attributesBuilder.toString());
                attributesBuilder.setLength(0);
                break;
        }

        for (int i = 0; i < shipComponent.getGoods().size(); i++) {
            switch (shipComponent.getGood(i).getColor()) {
                case RED:
                    attributesBuilder.append(RED_CRATE);
                    break;
                case YELLOW:
                    attributesBuilder.append(YELLOW_CRATE);
                    break;
                case BLUE:
                    attributesBuilder.append(BLUE_CRATE);
                    break;
                case GREEN:
                    attributesBuilder.append(GREEN_CRATE);
                    break;
            }
        }

        //DA DECIDERE SE TENERE:
        attributesBuilder.append("/" + shipComponent.getCapacity());

        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link Engine}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(Engine shipComponent) {
        attributes.clear();

        if (shipComponent.isDouble()) {
            attributesBuilder.append(YELLOW + "DOUBLE ENGINE" + RESET);
        } else {
            attributesBuilder.append(YELLOW + "ENGINE" + RESET);
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link Shield}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(Shield shipComponent) {
        attributes.clear();

        attributesBuilder.append(GREEN + "SHIELD" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append(GREEN + "GENERATOR" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    /**
     * Visits the provided {@link StructuralModule}.
     * Fills the {@link #attributes} with already formatted strings containing
     * the information about the provided instance of the ship component.
     *
     * @param shipComponent the ship component to be visited
     */
    public void visit(StructuralModule shipComponent) {
        attributes.clear();

        attributesBuilder.append(WHITE + "STRUCTURAL" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append(WHITE + "MODULE" + RESET);
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Returns the information about the <code>Class</code> visited.
     *
     * @return the <code>ArrayList</code> containing the information about the card or component visited.
     */
    public ArrayList<String> getAttributes() {
        return attributes;
    }
}
