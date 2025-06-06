package it.polimi.ingsw.view.gui.viewmodel.card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CardLevel;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class CardViewModel {

    private final StringProperty name = new SimpleStringProperty();
    private final ObjectProperty<CardLevel> level = new SimpleObjectProperty<>();
    private final BooleanProperty isTrialRunCard = new SimpleBooleanProperty();
    private final StringProperty uniqueID = new SimpleStringProperty();
    private final StringProperty frontImagePath = new SimpleStringProperty();
    private final StringProperty backImagePath = new SimpleStringProperty(); // Path for the back of the card


    private boolean firstTime = false;

    public CardViewModel(String frontImagePath, String id) {
        this.uniqueID.set(id);
        this.frontImagePath.set(frontImagePath);// Assumes a generic back image for all cards
    }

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
        if(!firstTime) {
            this.name.set(model.getName());
            this.level.set(model.getLevel());
            this.isTrialRunCard.set(model.isTrialRunCard());
            this.uniqueID.set(model.getUniqueID());

            firstTime= true;
        }
    }
}