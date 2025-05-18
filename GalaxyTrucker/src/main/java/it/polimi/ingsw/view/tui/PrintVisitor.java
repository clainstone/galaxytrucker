package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Goods.Goods;

import java.util.ArrayList;

/**
 *
 * @author Daniele Panza
 */
public class PrintVisitor {
    private ArrayList<String> attributes; //non sono sicuro. Ora vedo che combinare
    private StringBuilder attributesBuilder;
    private final ArrayList<String> PLANETS;

    private final String YELLOW_CRATE = "\uD83D\uDFE8";
    private final String BLUE_CRATE = "\uD83D\uDFE6";
    private final String RED_CRATE = "\uD83D\uDFE5";
    private final String GREEN_CRATE = "\uD83D\uDFE9";
    private final String PLANET1 = "\uD83E\uDE90";
    private final String PLANET2 = "\uD83C\uDF15";
    private final String PLANET3 = "\uD83C\uDF11";
    private final String PLANET4 = "\uD83C\uDF0F";
    private final String SMALL_FIRE = "\uD83E\uDE78";
    private final String BIG_FIRE = "\uD83D\uDD25";
    private final String SMALL_METEOR = "\u2604";
    private final String BIG_METEOR = "\uD83D\uDD25";

    public PrintVisitor() {
        attributes = new ArrayList<>();
        attributesBuilder = new StringBuilder();
        PLANETS = new ArrayList<>();
        PLANETS.add(PLANET1);
        PLANETS.add(PLANET2);
        PLANETS.add(PLANET3);
        PLANETS.add(PLANET4);
    }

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
        for(Goods goods : card.getGoodsList()) {
            switch(goods.getColor()) {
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

    public void visit(CombatZoneCard card) {
        attributes.clear();

        attributesBuilder.append("COMBAT ZONE");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        attributesBuilder.append("First criterion: ");
        switch(card.getFirstCriterion()) {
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
        switch(firstPenalty.getType()) {
            case CREW:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " crewmembers lost");
                break;
            case DAYS:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " travel days lost");
                break;
            case SHOTS:
                attributesBuilder.append(firstPenalty.getShotsList().size() + " shots incoming");

                //RIGA SOPRA DA SOSTITUIRE CON QUESTA;
                //attributesBuilder.append(firstPenalty.getNumOfShots().get() + " shots incoming");
                break;
            case GOODS:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " goods lost");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if(firstPenalty.getType() == PenaltyType.SHOTS) {
            ArrayList<CannonFire> shotsList = firstPenalty.getShotsList();
            for(int i = 0; i < shotsList.size(); i++) {
                CannonFire currentShot = shotsList.get(i);
                switch(currentShot.getDirection()) {
                    case TOP:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.TOP) {
                            attributesBuilder.append("Top: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.TOP) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case BOTTOM:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.BOTTOM) {
                            attributesBuilder.append("Bottom: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.BOTTOM) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case LEFT:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.LEFT) {
                            attributesBuilder.append("Left: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.LEFT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case RIGHT:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.RIGHT) {
                            attributesBuilder.append("Right: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.RIGHT) {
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
        switch(card.getSecondCriterion()) {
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
        switch(secondPenalty.getType()) {
            case CREW:
                attributesBuilder.append(secondPenalty.getLostItems().get() + " crewmembers lost");
                break;
            case DAYS:
                attributesBuilder.append(secondPenalty.getLostItems().get() + " travel days lost");
                break;
            case SHOTS:
                attributesBuilder.append(secondPenalty.getShotsList().size() + " shots incoming");

                //RIGA SOPRA DA SOSTITUIRE CON QUESTA;
                //attributesBuilder.append(secondPenalty.getNumOfShots().get() + " shots incoming");
                break;
            case GOODS:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " goods lost");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if(secondPenalty.getType() == PenaltyType.SHOTS) {
            ArrayList<CannonFire> shotsList = secondPenalty.getShotsList();
            for(int i = 0; i < shotsList.size(); i++) {
                CannonFire currentShot = shotsList.get(i);
                switch(currentShot.getDirection()) {
                    case TOP:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.TOP) {
                            attributesBuilder.append("Top: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.TOP) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case BOTTOM:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.BOTTOM) {
                            attributesBuilder.append("Bottom: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.BOTTOM) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case LEFT:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.LEFT) {
                            attributesBuilder.append("Left: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.LEFT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case RIGHT:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.RIGHT) {
                            attributesBuilder.append("Right: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.RIGHT) {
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
        switch(card.getThirdCriterion()) {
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
        switch(thirdPenalty.getType()) {
            case CREW:
                attributesBuilder.append(thirdPenalty.getLostItems().get() + " crewmembers lost");
                break;
            case DAYS:
                attributesBuilder.append(thirdPenalty.getLostItems().get() + " travel days lost");
                break;
            case SHOTS:
                attributesBuilder.append(thirdPenalty.getShotsList().size() + " shots incoming");

                //RIGA SOPRA DA SOSTITUIRE CON QUESTA;
                //attributesBuilder.append(thirdPenalty.getNumOfShots().get() + " shots incoming");
                break;
            case GOODS:
                attributesBuilder.append(firstPenalty.getLostItems().get() + " goods lost");
                break;
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        if(thirdPenalty.getType() == PenaltyType.SHOTS) {
            ArrayList<CannonFire> shotsList = thirdPenalty.getShotsList();
            for(int i = 0; i < shotsList.size(); i++) {
                CannonFire currentShot = shotsList.get(i);
                switch(currentShot.getDirection()) {
                    case TOP:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.TOP) {
                            attributesBuilder.append("Top: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.TOP) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case BOTTOM:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.BOTTOM) {
                            attributesBuilder.append("Bottom: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.BOTTOM) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case LEFT:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.LEFT) {
                            attributesBuilder.append("Left: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.LEFT) {
                            attributes.add(attributesBuilder.toString());
                            attributesBuilder.setLength(0);
                        }
                        break;
                    case RIGHT:
                        if(i == 0 || shotsList.get(i-1).getDirection() != Direction.RIGHT) {
                            attributesBuilder.append("Right: ");
                        }
                        if(currentShot.getSize() == Size.SMALL) {
                            attributesBuilder.append(SMALL_FIRE);
                        } else {
                            attributesBuilder.append(BIG_FIRE);
                        }
                        if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.RIGHT) {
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

    public void visit(EpidemicCard card) {
        attributes.clear();

        attributesBuilder.append("EPIDEMIC");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    public void visit(MeteorCard card) {
        attributes.clear();

        attributesBuilder.append("METEOR SWARM");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);

        ArrayList<Meteor> meteorList = card.getMeteorsList();
        for(int i = 0; i < meteorList.size(); i++) {
            Meteor currentMeteor = meteorList.get(i);
            switch(currentMeteor.getMeteorDirection()) {
                case TOP:
                    if(i == 0 || meteorList.get(i-1).getMeteorDirection() != Direction.TOP) {
                        attributesBuilder.append("Top: ");
                    }
                    if(currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (meteorList.size()-1) && meteorList.get(i+1).getMeteorDirection() != Direction.TOP) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case BOTTOM:
                    if(i == 0 || meteorList.get(i-1).getMeteorDirection() != Direction.BOTTOM) {
                        attributesBuilder.append("Bottom: ");
                    }
                    if(currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (meteorList.size()-1) && meteorList.get(i+1).getMeteorDirection() != Direction.BOTTOM) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case LEFT:
                    if(i == 0 || meteorList.get(i-1).getMeteorDirection() != Direction.LEFT) {
                        attributesBuilder.append("Left: ");
                    }
                    if(currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (meteorList.size()-1) && meteorList.get(i+1).getMeteorDirection() != Direction.LEFT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case RIGHT:
                    if(i == 0 || meteorList.get(i-1).getMeteorDirection() != Direction.RIGHT) {
                        attributesBuilder.append("Right: ");
                    }
                    if(currentMeteor.getMeteorSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (meteorList.size()-1) && meteorList.get(i+1).getMeteorDirection() != Direction.RIGHT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
            }
        }
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

    public void visit(OpenSpaceCard card) {
        attributes.clear();

        attributesBuilder.append("OPEN SPACE");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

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
        for(int i = 0; i < shotsList.size(); i++) {
            CannonFire currentShot = shotsList.get(i);
            switch(currentShot.getDirection()) {
                case TOP:
                    if(i == 0 || shotsList.get(i-1).getDirection() != Direction.TOP) {
                        attributesBuilder.append("Top: ");
                    }
                    if(currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.TOP) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case BOTTOM:
                    if(i == 0 || shotsList.get(i-1).getDirection() != Direction.BOTTOM) {
                        attributesBuilder.append("Bottom: ");
                    }
                    if(currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.BOTTOM) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case LEFT:
                    if(i == 0 || shotsList.get(i-1).getDirection() != Direction.LEFT) {
                        attributesBuilder.append("Left: ");
                    }
                    if(currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.LEFT) {
                        attributes.add(attributesBuilder.toString());
                        attributesBuilder.setLength(0);
                    }
                    break;
                case RIGHT:
                    if(i == 0 || shotsList.get(i-1).getDirection() != Direction.RIGHT) {
                        attributesBuilder.append("Right: ");
                    }
                    if(currentShot.getSize() == Size.SMALL) {
                        attributesBuilder.append(SMALL_FIRE);
                    } else {
                        attributesBuilder.append(BIG_FIRE);
                    }
                    if(i != (shotsList.size()-1) && shotsList.get(i+1).getDirection() != Direction.RIGHT) {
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
        for(int i = 0; i < planetList.size(); i++) {
            Planet planet = planetList.get(i);
            attributesBuilder.append(PLANETS.get(i) + ": ");
            for(Goods goods : planet.getGoodsList()) {
                switch(goods.getColor()) {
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

    public void visit(SabotageCard card) {
        attributes.clear();

        attributesBuilder.append("SABOTAGE");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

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

    public void visit(StardustCard card) {
        attributes.clear();

        attributesBuilder.append("STARDUST");
        attributes.add(attributesBuilder.toString());
        attributesBuilder.setLength(0);
    }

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
        for(Goods goods : card.getRewardGoodsList()) {
            switch(goods.getColor()) {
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

    public ArrayList<String> getAttributes() {
        return attributes;
    }
}
