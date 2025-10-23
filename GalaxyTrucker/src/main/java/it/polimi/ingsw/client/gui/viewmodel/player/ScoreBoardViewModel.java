package it.polimi.ingsw.client.gui.viewmodel.player;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.model.Player.ScoreBoard;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class ScoreBoardViewModel implements ViewModelUpdatableFromPOJO<ScoreBoard> {

    private final IntegerProperty creditsFromCards = new SimpleIntegerProperty();
    private final IntegerProperty creditsFromSelling = new SimpleIntegerProperty();
    private final IntegerProperty arrivalOrderBonus = new SimpleIntegerProperty();
    private final IntegerProperty lostComponents = new SimpleIntegerProperty();
    private final BooleanProperty wonCutestShip = new SimpleBooleanProperty();
    private final BooleanProperty earlyLanded = new SimpleBooleanProperty();
    private ScoreBoard model;

/*================================CONSTRUCTORS AREA==================================*/
    public ScoreBoardViewModel() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    public IntegerProperty creditsFromCardsProperty() {
        return creditsFromCards;
    }

    public IntegerProperty creditsFromSellingProperty() {
        return creditsFromSelling;
    }

    public IntegerProperty arrivalOrderBonusProperty() {
        return arrivalOrderBonus;
    }

    public IntegerProperty lostComponentsProperty() {
        return lostComponents;
    }

    public BooleanProperty wonCutestShipProperty() {
        return wonCutestShip;
    }

    public BooleanProperty earlyLandedProperty() {
        return earlyLanded;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ScoreBoard model) {
        this.model = model;

        this.creditsFromCards.set(model.getCreditsFromCards());
        this.creditsFromSelling.set(model.getCreditsFromSelling());
        this.arrivalOrderBonus.set(model.getArrivalOrderBonus());
        this.lostComponents.set(model.getLostComponents());
        this.wonCutestShip.set(model.isWonCutestShip());
        this.earlyLanded.set(model.isEarlyLanded());
    }


}
