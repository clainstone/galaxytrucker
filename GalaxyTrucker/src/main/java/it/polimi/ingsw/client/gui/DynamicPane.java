package it.polimi.ingsw.client.gui;

import java.util.function.Consumer;

public interface DynamicPane {

    public void showError(String text);
    public void showInfo(String text);
    public void showConfirmationDialog(Consumer<Boolean> callback,String title,String... choices);


}
