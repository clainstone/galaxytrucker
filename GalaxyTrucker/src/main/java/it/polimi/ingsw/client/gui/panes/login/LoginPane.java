package it.polimi.ingsw.client.gui.panes.login;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.client.gui.utils.UIFactory;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.Property;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginPane extends StackPane implements DynamicPane {

    private static final double LAYER_SCALING_PERCENTAGE = 0.6;
    private static final int VBOX_SPACING = 30;
    private static final int HBOX_SPACING = 20;
    private static final int PADDING = 15;

    /**
     * Start/exit/credits
     */
    private final VBox firstLayer;

    /**
     * Network type choice
     */
    private final VBox secondLayer;

    /**
     * Connection/reconnection
     */
    private final VBox thirdLayer;

    /**
     * Number of players selection
     */
    private final VBox fourthLayer;

    /**
     * Wait screen
     */
    private final VBox fifthLayer;

    private ChangeListener<StatusCode> gameChoiceStatusCodeListener;
    private ChangeListener<PlayerStateName> gameChoicePlayerStateNameListener;
    private ChangeListener<PlayerStateName> nickChoicePlayerStateNameListener;
    private ChangeListener<StatusCode> nickChoiceStatusCodeListener;
    private ChangeListener<StatusCode> backButtonStatusCodeListener;
    private ChangeListener<PlayerStateName> gameCreatedPlayerStateNameListener;


    private ToggleGroup connectionTypeGroup;
    private TextField nicknameTextField;
    private Button submitButton;

    public LoginPane() {
        setupWallpaper();

        firstLayer = createFirstLayer();
        secondLayer = createSecondLayer();
        thirdLayer = createThirdLayer();
        fourthLayer = createFourthLayer();
        fifthLayer = createFifthLayer();
        createGameCreatedListener();
        this.getChildren().addAll(firstLayer, secondLayer, thirdLayer, fourthLayer, fifthLayer);
        showLayer(firstLayer);
    }

    private void setupWallpaper() {
        Image wallpaperImage = new Image(AppConstants.BACKGROUND_PATH);
        ImageView wallpaper = new ImageView(wallpaperImage);
        wallpaper.fitWidthProperty().bind(this.widthProperty());
        wallpaper.fitHeightProperty().bind(this.heightProperty());
        this.getChildren().add(wallpaper);
    }

    private VBox createFirstLayer() {
        VBox layer = UIFactory.createVBox(this, VBOX_SPACING, PADDING, LAYER_SCALING_PERCENTAGE);

        Button startButton = UIFactory.createButton("START");
        startButton.setOnAction(event -> showLayer(secondLayer));

        Button exitButton = UIFactory.createButton("EXIT");
        exitButton.setOnAction(event -> GUIClientController.getInstance().exit());

        Button creditsButton = UIFactory.createButton("CREDITS");
        creditsButton.setOnAction(event -> showInfo("Game created by Polimi"));

        layer.getChildren().addAll(startButton, exitButton, creditsButton);
        return layer;
    }

    private VBox createSecondLayer() {
        VBox layer = UIFactory.createVBox(this, VBOX_SPACING, PADDING, LAYER_SCALING_PERCENTAGE);

        Label networkLabel = new Label("Choose your network technology");

        Button rmiButton = UIFactory.createButton("RMI");
        rmiButton.setOnAction(event -> {
            CommandGenerator.getInstance().chooseNetworkTechnologyCommand(1);
            showLayer(thirdLayer);
        });

        Button tcpButton = UIFactory.createButton("TCP");
        tcpButton.setOnAction(event -> {
            CommandGenerator.getInstance().chooseNetworkTechnologyCommand(2);
            showLayer(thirdLayer);
        });

        Button backButton = UIFactory.createButton("BACK");
        backButton.setOnAction(event -> showLayer(firstLayer));

        HBox buttonBox = new HBox(HBOX_SPACING, rmiButton, tcpButton);
        buttonBox.setAlignment(Pos.CENTER);

        layer.getChildren().addAll(networkLabel, buttonBox, backButton);
        return layer;
    }

    private VBox createThirdLayer() {
        VBox layer = UIFactory.createVBox(this, VBOX_SPACING, PADDING, LAYER_SCALING_PERCENTAGE);

        connectionTypeGroup = new ToggleGroup();
        ToggleButton connectionButton = UIFactory.createToggleButton("Create a game", CommandName.CONN, connectionTypeGroup);
        ToggleButton reconnectionButton = UIFactory.createToggleButton("Reconnect to a game", CommandName.RECONN, connectionTypeGroup);
        connectionButton.setSelected(true);

        HBox switchBox = new HBox(HBOX_SPACING, connectionButton, reconnectionButton);
        switchBox.setAlignment(Pos.CENTER);

        nicknameTextField = new TextField();
        nicknameTextField.setPromptText("Type your nickname");
        nicknameTextField.setPrefWidth(350);
        nicknameTextField.setPrefHeight(50);
        nicknameTextField.setMaxWidth(350);

        submitButton = UIFactory.createButton("SUBMIT");
        submitButton.setOnAction(event -> handleNickSubmit());

        Button backButton = UIFactory.createButton("BACK");
        backButton.setOnAction(event -> {
            handleBackButton();
        });

        layer.getChildren().addAll(switchBox, nicknameTextField, submitButton, backButton);
        return layer;
    }

    private VBox createFourthLayer() {
        VBox layer = UIFactory.createVBox(this, VBOX_SPACING, PADDING, LAYER_SCALING_PERCENTAGE);

        ObservableList<String> gameChoices = FXCollections.observableArrayList("TRIAL GAME", "LEVEL TWO GAME");
        ComboBox<String> gameChoicesList = new ComboBox<>(gameChoices);
        gameChoicesList.getSelectionModel().select(0);


        ObservableList<Integer> playerNumberList = FXCollections.observableArrayList(2, 3, 4);
        ComboBox<Integer> playerNumberChoiceList = new ComboBox<>(playerNumberList);
        playerNumberChoiceList.getSelectionModel().select(0);

        Button submitButton = UIFactory.createButton("SUBMIT");
        submitButton.setOnAction(event -> handleGameChoiceSubmit(gameChoicesList, playerNumberChoiceList));


        HBox choicheBox = new HBox(HBOX_SPACING);
        choicheBox.getChildren().addAll(gameChoicesList, playerNumberChoiceList);
        choicheBox.setAlignment(Pos.CENTER);

        Button backButton = UIFactory.createButton("BACK");
        backButton.setOnAction(event -> {
            handleBackButton();
        });


        layer.getChildren().addAll(choicheBox, submitButton, backButton);
        return layer;
    }

    private VBox createFifthLayer() {
        VBox layer = UIFactory.createVBox(this, VBOX_SPACING, PADDING, LAYER_SCALING_PERCENTAGE);

        Label waitLabel = new Label("Waiting for other players...");
        waitLabel.setAlignment(Pos.CENTER);

        Button backButton = UIFactory.createButton("BACK");
        backButton.setOnAction(event -> {
            handleBackButton();
        });

        layer.getChildren().addAll(waitLabel, backButton);
        return layer;
    }


    private void handleGameChoiceSubmit(ComboBox<String> gameChoicesList, ComboBox<Integer> playerNumberChoiceList) {
        Request request = new Request();
        gameChoiceStatusCodeListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                if (newVal.equals(StatusCode.OK)) {
                    System.out.println("Game choice successful.");
                    showInfo("Game choice successful");

                    //TODO transizione alla vista della flightboard
                } else {
                    showError("Game choice failed.");
                }
                request.getStatusCodeProperty().removeListener(gameChoiceStatusCodeListener);
            });
        };
        gameChoicePlayerStateNameListener = (obs, oldVal, newVal) -> {
            if(newVal!=null) {
                if (newVal.equals(PlayerStateName.WAIT)) {
                    showLayer(fifthLayer);
                }
            }
            GUIClientController.getInstance().getCurrentState().removeListener(gameChoicePlayerStateNameListener);
        };

        request.getStatusCodeProperty().addListener(gameChoiceStatusCodeListener);
        GUIClientController.getInstance().getCurrentState().addListener(gameChoicePlayerStateNameListener);


        String gameChoice = gameChoicesList.getSelectionModel().getSelectedItem();
        int playerNumber = playerNumberChoiceList.getSelectionModel().getSelectedItem();
        boolean isTrialGame = gameChoice.equals("TRIAL GAME");
        CommandGenerator.getInstance().gameChoiceCommand(request, Boolean.toString(isTrialGame), Integer.toString(playerNumber));
    }

    private void handleNickSubmit() {
        String nickname = nicknameTextField.getText().trim();
        if (nickname.isEmpty()) {
            showError("Nickname cannot be empty.");
            return;
        }
        Toggle selectedToggle = connectionTypeGroup.getSelectedToggle();
        if (selectedToggle == null) {
            showError("Please select a connection type.");
            return;
        }
        Request request = new Request();


        nickChoiceStatusCodeListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                if (newVal.equals(StatusCode.BAD_REQUEST)) {
                    showLayer(secondLayer);
                    GUIClientController.getInstance().setNickname(null);
                    showError("Connection failed.");
                }
                request.getStatusCodeProperty().removeListener(nickChoiceStatusCodeListener);
            });
        };
        nickChoicePlayerStateNameListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                CommandName command = (CommandName) selectedToggle.getUserData();
                if (newVal != null) {
                    switch ((PlayerStateName) newVal) {
                        case CHOOSE_NUM_OF_PLAYERS:
                            showLayer(fourthLayer);
                            break;

                        case WAIT:
                            if (command == CommandName.CONN) {
                                showLayer(fifthLayer);
                            } else {
                                navigateToFlightBoard();
                            }
                            break;

                        case CHOOSE_NETWORK_TECHNOLOGY, CHOOSE_NICKNAME:
                            break;
                        default:
                            if (command == CommandName.RECONN) {
                                navigateToFlightBoard();
                                System.out.println("hola");
                                triggerPlayerStateRefresh();
                            }
                            break;
                    }
                }

                GUIClientController.getInstance().getCurrentState().removeListener(nickChoicePlayerStateNameListener);
            });
        };

        request.getStatusCodeProperty().addListener(nickChoiceStatusCodeListener);
        GUIClientController.getInstance().getCurrentState().addListener(nickChoicePlayerStateNameListener);
        CommandName command = (CommandName) selectedToggle.getUserData();
        if (command == CommandName.CONN) {
            CommandGenerator.getInstance().connectCommand(nickname, request);
        } else if (command == CommandName.RECONN) {
            CommandGenerator.getInstance().reconnectCommand(nickname, request);
        }
    }

    private void handleBackButton() {
        if (GUIClientController.getInstance().getNickname() != null) {
            Request request = new Request();

            backButtonStatusCodeListener = (obs, oldVal, newVal) -> {
                Platform.runLater(() -> {
                    if (newVal.equals(StatusCode.OK)) {
                        System.out.println("Disconnection successful.");
                        showInfo("Disconnection successful");
                        showLayer(secondLayer);
                        nicknameTextField.clear();
                        GUIClientController.getInstance().setNickname(null);
                    } else showError("Disconnection failed.");
                    request.getStatusCodeProperty().removeListener(backButtonStatusCodeListener);
                });
            };
            request.getStatusCodeProperty().addListener(backButtonStatusCodeListener);
            CommandGenerator.getInstance().disconnectCommand(request);
        } else {
            showLayer(secondLayer);
        }
    }

    private void createGameCreatedListener() {
        gameCreatedPlayerStateNameListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                if(newVal!=null) {
                    if (newVal.equals(PlayerStateName.CHOOSING_ROCKET)) {
                        navigateToFlightBoard();
                    }
                }
            });

        };
        GUIClientController.getInstance().getCurrentState().addListener(gameCreatedPlayerStateNameListener);
    }

    private void showLayer(VBox layerToShow) {
        firstLayer.setVisible(firstLayer == layerToShow);
        secondLayer.setVisible(secondLayer == layerToShow);
        thirdLayer.setVisible(thirdLayer == layerToShow);
        fourthLayer.setVisible(fourthLayer == layerToShow);
        fifthLayer.setVisible(fifthLayer == layerToShow);
    }


    @Override
    public void showError(String text) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(text);
            alert.showAndWait();
        });
    }

    @Override
    public void showInfo(String text) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information");
            alert.setHeaderText(null);
            alert.setContentText(text);
            alert.show();
        });
    }

    @Override
    public void showConfirmationDialog(Consumer<Boolean> callback, String title, String... choices) {
        //TODO
    }

    @Override
    public TranslateTransition translate(Direction direction, boolean wasCurrentPane) {
        return StageManager.getInstance().translateTransition(this, direction, wasCurrentPane);
    }

    private void navigateToFlightBoard() {
        GUIClientController.getInstance().getCurrentState().removeListener(gameCreatedPlayerStateNameListener);
        StageManager.getInstance().createOtherStages();
        StageManager.getInstance().showStage(StageNames.FLIGHT_BOARD_STAGE, Direction.LEFT);
    }


    /**
     * Manually triggers player state listeners.
     * Useful after reconnection to synchronize the UI with the current state.
     */
    private void triggerPlayerStateRefresh() {
        ObjectProperty<PlayerStateName> stateProperty = GUIClientController.getInstance().getCurrentState();
        PlayerStateName currentState = stateProperty.get();

        // Reassign the same value to trigger listeners
        stateProperty.set(null);
        stateProperty.set(currentState);
    }



}