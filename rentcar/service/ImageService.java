package rentcar.service;

import javafx.scene.image.Image;

public class ImageService {
    
    public static Image getCarImage(String imageName) {
        try {
            // Simple path - just use image name
            return new Image("/rentcar/view/images/" + imageName);
        } catch (Exception e) {
            // Return null if image not found - no errors
            return null;
        }
    }
}