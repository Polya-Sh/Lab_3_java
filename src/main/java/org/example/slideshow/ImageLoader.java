package org.example.slideshow;

import javafx.scene.image.Image;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageLoader {
    public static Image loadFromFile(File file) {
        if (file != null && file.exists()) {
            try {
                InputStream inputStream = new FileInputStream(file);
                Image image = new Image(inputStream);
                inputStream.close();
                return image;
            } catch (IOException e) {
                System.err.println("Ошибка загрузки изображения: " + e.getMessage());
                return null;
            }
        }
        return null;
    }

    public static Image loadFromResource(String path) {
        try {
            InputStream inputStream = ImageLoader.class.getResourceAsStream(path);
            if (inputStream != null) {
                Image image = new Image(inputStream);
                inputStream.close();
                return image;
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки ресурса: " + e.getMessage());
        }
        return null;
    }
}