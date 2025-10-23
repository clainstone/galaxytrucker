package it.polimi.ingsw.client.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class MainGUI extends Application {
    private static final Logger log = LogManager.getLogger(MainGUI.class);

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Galaxy Trucker");
        try {
            Parameters params = getParameters();
            List<String> rawParams = params.getRaw();
            if (rawParams.size() < 2) {
                System.err.println("Usage: java -jar your-jar-file.jar <ip> <port>");
                System.exit(1);
            }
            String ip = rawParams.get(0);
            int port = Integer.parseInt(rawParams.get(1));
            GUIClientController.getInstance().start(primaryStage, ip, port);
            primaryStage.show();
        } catch (NumberFormatException e) {
            e.printStackTrace();
            System.err.println("Invalid port number. Please try again.");
            System.exit(1);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("An unexpected error occurred during startup", e);
            System.exit(1);
        }
    }

    @Override
    public void stop() throws Exception {
        GUIClientController.getInstance().exit();
    }
}
