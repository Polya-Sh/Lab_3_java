package org.example.slideshow;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class SlideshowController implements Initializable {

    @FXML private ImageView imageView;
    @FXML private Label counterLabel;
    @FXML private Label fileInfoLabel;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Button firstButton;
    @FXML private Button lastButton;
    @FXML private Button autoPlayButton;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private ComboBox<String> effectComboBox;
    @FXML private StackPane imageContainer;

    private ImageCollection imageCollection;
    private Iterator iterator;
    private File currentDirectory;
    private Timeline autoPlayTimeline;
    private boolean isAutoPlaying = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupUI();
        loadImages();
        setupEventHandlers();
    }

    private void setupUI() {
        filterComboBox.getItems().addAll("Все изображения", "JPG", "PNG", "GIF");
        filterComboBox.setValue("Все изображения");

        effectComboBox.getItems().addAll("Исчезание", "Сдвиг", "Масштабирование");
        effectComboBox.setValue("Исчезание");
    }

    private void setupEventHandlers() {
        prevButton.setOnAction(e -> showPreviousImage());
        nextButton.setOnAction(e -> showNextImage());
        firstButton.setOnAction(e -> showFirstImage());
        lastButton.setOnAction(e -> showLastImage());
        autoPlayButton.setOnAction(e -> toggleAutoPlay());
        filterComboBox.setOnAction(e -> applyFilter());
    }

    private void loadImages() {
        try {
            String userDir = System.getProperty("user.dir");
            File imagesDir = new File(userDir, "images");

            if (!imagesDir.exists()) {
                imagesDir.mkdir();
                System.out.println("Создана папка для изображений: " + imagesDir.getAbsolutePath());
                System.out.println("Пожалуйста, добавьте изображения в папку 'images'");

                Label messageLabel = new Label("Добавьте изображения в папку:\n" + imagesDir.getAbsolutePath());
                messageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
                imageContainer.getChildren().add(messageLabel);
                return;
            }

            currentDirectory = imagesDir;
            String filter = getFilterString(filterComboBox.getValue());
            imageCollection = new ImageCollection(currentDirectory, filter);
            iterator = imageCollection.getIterator();

            if (imageCollection.size() > 0) {
                displayCurrentImage();
            } else {
                showNoImagesMessage();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorMessage("Ошибка загрузки изображений: " + e.getMessage());
        }
    }

    private void applyFilter() {
        if (imageCollection != null && currentDirectory != null) {
            String filter = getFilterString(filterComboBox.getValue());
            imageCollection.setFilter(filter);
            iterator = imageCollection.getIterator();

            if (imageCollection.size() > 0) {
                displayCurrentImage();
            } else {
                showNoImagesMessage();
            }
        }
    }

    private String getFilterString(String filterName) {
        switch (filterName) {
            case "JPG": return "jpg";
            case "PNG": return "png";
            case "GIF": return "gif";
            default: return "all";
        }
    }

    private void displayCurrentImage() {
        if (imageCollection.size() > 0 && iterator != null) {
            int currentIndex = iterator.getCurrentIndex();
            File currentFile = imageCollection.getFile(currentIndex);

            if (currentFile != null) {
                Image image = ImageLoader.loadFromFile(currentFile);
                if (image != null) {
                    imageView.setImage(image);
                    updateCounter();
                    updateFileInfo(currentFile);
                }
            }
        }
    }

    private void updateCounter() {
        if (imageCollection != null && iterator != null) {
            int current = iterator.getCurrentIndex() + 1;
            int total = imageCollection.size();
            counterLabel.setText(current + " из " + total);
        } else {
            counterLabel.setText("0 из 0");
        }
    }

    private void updateFileInfo(File file) {
        if (file != null) {
            String fileName = file.getName();
            long fileSize = file.length() / 1024; // в KB
            fileInfoLabel.setText(fileName + " (" + fileSize + " KB)");
        } else {
            fileInfoLabel.setText("");
        }
    }

    private void showNoImagesMessage() {
        imageView.setImage(null);
        counterLabel.setText("0 из 0");
        fileInfoLabel.setText("Нет изображений в папке");
    }

    private void showErrorMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showPreviousImage() {
        if (imageCollection != null && imageCollection.size() > 0) {
            File file = (File) iterator.preview();
            applyTransition(() -> {
                if (file != null) {
                    Image image = ImageLoader.loadFromFile(file);
                    if (image != null) {
                        imageView.setImage(image);
                        updateCounter();
                        updateFileInfo(file);
                    }
                }
            });
        }
    }

    private void showNextImage() {
        if (imageCollection != null && imageCollection.size() > 0) {
            File file = (File) iterator.next();
            applyTransition(() -> {
                if (file != null) {
                    Image image = ImageLoader.loadFromFile(file);
                    if (image != null) {
                        imageView.setImage(image);
                        updateCounter();
                        updateFileInfo(file);
                    }
                }
            });
        }
    }

    private void showFirstImage() {
        if (imageCollection != null && imageCollection.size() > 0) {
            if (iterator instanceof ImageCollection.ImageFileIterator) {
                ImageCollection.ImageFileIterator customIterator =
                        (ImageCollection.ImageFileIterator) iterator;
                customIterator.setCurrentIndex(0);
                displayCurrentImage();
            }
        }
    }

    private void showLastImage() {
        if (imageCollection != null && imageCollection.size() > 0) {
            if (iterator instanceof ImageCollection.ImageFileIterator) {
                ImageCollection.ImageFileIterator customIterator =
                        (ImageCollection.ImageFileIterator) iterator;
                customIterator.setCurrentIndex(imageCollection.size() - 1);
                displayCurrentImage();
            }
        }
    }

    private void applyTransition(Runnable updateImage) {
        String effect = effectComboBox.getValue();

        switch (effect) {
            case "Исчезание":
                applyFadeTransition(updateImage);
                break;
            case "Сдвиг":
                applySlideTransition(updateImage);
                break;
            case "Масштабирование":
                applyScaleTransition(updateImage);
                break;
            default:
                updateImage.run();
        }
    }

    private void applyFadeTransition(Runnable updateImage) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), imageView);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(event -> {
            updateImage.run();
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), imageView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });

        fadeOut.play();
    }

    private void applySlideTransition(Runnable updateImage) {
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), imageView);
        slideOut.setFromX(0);
        slideOut.setToX(-imageView.getFitWidth());

        slideOut.setOnFinished(event -> {
            updateImage.run();
            imageView.setTranslateX(imageView.getFitWidth());
            TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), imageView);
            slideIn.setFromX(imageView.getFitWidth());
            slideIn.setToX(0);
            slideIn.play();
        });

        slideOut.play();
    }

    private void applyScaleTransition(Runnable updateImage) {
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(300), imageView);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.0);
        scaleOut.setToY(0.0);

        scaleOut.setOnFinished(event -> {
            updateImage.run();
            ScaleTransition scaleIn = new ScaleTransition(Duration.millis(300), imageView);
            scaleIn.setFromX(0.0);
            scaleIn.setFromY(0.0);
            scaleIn.setToX(1.0);
            scaleIn.setToY(1.0);
            scaleIn.play();
        });

        scaleOut.play();
    }

    private void toggleAutoPlay() {
        if (isAutoPlaying) {
            stopAutoPlay();
        } else {
            startAutoPlay();
        }
    }

    private void startAutoPlay() {
        isAutoPlaying = true;
        autoPlayButton.setText("Стоп");

        autoPlayTimeline = new Timeline(new KeyFrame(Duration.seconds(3), event -> {
            showNextImage();
        }));
        autoPlayTimeline.setCycleCount(Timeline.INDEFINITE);
        autoPlayTimeline.play();
    }

    private void stopAutoPlay() {
        isAutoPlaying = false;
        autoPlayButton.setText("Авто");

        if (autoPlayTimeline != null) {
            autoPlayTimeline.stop();
        }
    }
}