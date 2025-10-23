package it.polimi.ingsw.client.gui.viewmodel.card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CardLevel;
import javafx.beans.property.*;

public class CardViewModel {

    private final String prefix = "/graphic/cards";

    private final String levelOneBackPath = getClass().getResource(prefix + "/GT-cards_I_IT_0121.jpg").toString();
    private final String levelTwoBackPath = getClass().getResource(prefix + "/GT-cards_II_IT_0121.jpg").toString();


    private final StringProperty name = new SimpleStringProperty();
    private final ObjectProperty<CardLevel> level = new SimpleObjectProperty<>();
    private final BooleanProperty isTrialRunCard = new SimpleBooleanProperty();
    private final StringProperty uniqueID = new SimpleStringProperty();
    private final StringProperty frontImagePath = new SimpleStringProperty();
    private final StringProperty backImagePath = new SimpleStringProperty(); // Path for the back of the card


    private boolean firstTime = false;

/*================================CONSTRUCTORS AREA==================================*/
    public CardViewModel(String frontImagePath, String id) {
        this.uniqueID.set(id);
        this.frontImagePath.set(prefix + frontImagePath);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty nameProperty() {
        return name;
    }

    public ObjectProperty<CardLevel> levelProperty() {
        return level;
    }

    public BooleanProperty isTrialRunCardProperty() {
        return isTrialRunCard;
    }

    public StringProperty uniqueIDProperty() {
        return uniqueID;
    }

    public StringProperty frontImagePathProperty() {
        return frontImagePath;
    }

    public StringProperty backImagePathProperty() {
        return backImagePath;
    }

    public void updateOnceFromModel(Card model) {

        //Update only the first time
        if (!firstTime) {
            this.name.set(model.getName());
            this.level.set(model.getLevel());
            this.isTrialRunCard.set(model.isTrialRunCard());
            if (model.getLevel() == CardLevel.ONE) {
                setBackImagePath(CardLevel.ONE);
            } else {
                setBackImagePath(CardLevel.TWO);
            }
            firstTime = true;
        }
    }

//*================================SETTERS AREA==================================*/
    public void setBackImagePath(CardLevel level) {
        switch (level) {
            case ONE -> {
                backImagePath.set(levelOneBackPath);
            }
            case TWO -> {
                backImagePath.set(levelTwoBackPath);
            }
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object other) {
        if (other == null) return false;
        if (other == this) return true;
        if (other.getClass() != CardViewModel.class) return false;
        CardViewModel otherCard = (CardViewModel) other;
        return this.uniqueID.get().equals(otherCard.uniqueID.get());
    }

    @Override
    public int hashCode() {
        return this.uniqueID.hashCode();
    }


}