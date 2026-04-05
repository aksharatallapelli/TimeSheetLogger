package controller;

import app.MainApp;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;

public class SplashController {

    @FXML
    private StackPane splashRoot;

    @FXML
    private Label taglineLabel;

    @FXML
    private Label loadingLabel;

    @FXML
    public void initialize() {
        // 1️⃣ Load video
        String videoPath = getClass().getResource("/videos/tsl_splash.mp4").toExternalForm();
        Media media = new Media(videoPath);
        MediaPlayer mediaPlayer = new MediaPlayer(media);
        MediaView mediaView = new MediaView(mediaPlayer);

        mediaView.setPreserveRatio(true);
        mediaView.setFitWidth(800);
        mediaView.setFitHeight(450);

        // 2️⃣ Add video to root behind labels
        splashRoot.getChildren().add(0, mediaView); // add behind labels

        // 3️⃣ Loading dots animation
        Timeline dotsTimeline = new Timeline(
                new KeyFrame(Duration.seconds(0), e -> loadingLabel.setText("Loading.")),
                new KeyFrame(Duration.seconds(0.5), e -> loadingLabel.setText("Loading..")),
                new KeyFrame(Duration.seconds(1), e -> loadingLabel.setText("Loading...")),
                new KeyFrame(Duration.seconds(1.5), e -> loadingLabel.setText("Loading...."))
        );
        dotsTimeline.setCycleCount(Timeline.INDEFINITE);
        dotsTimeline.play();

        dotsTimeline.play();

        // 4️⃣ Play video
        mediaPlayer.play();

        // 5️⃣ Transition to Login screen when video ends
        mediaPlayer.setOnEndOfMedia(() -> {
            MainApp.loadWelcome(); // Replace with your actual method in MainApp
//            splashRoot.getScene().getWindow().hide(); // close splash window
        });
    }
}