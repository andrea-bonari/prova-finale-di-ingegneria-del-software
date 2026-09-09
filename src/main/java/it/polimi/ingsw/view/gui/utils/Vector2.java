package it.polimi.ingsw.view.gui.utils;

import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public record Vector2(double x, double y) {
    public Vector2 add(Vector2 other) {
        return new Vector2(this.x + other.x, this.y + other.y);
    }

    public Vector2 subtract(Vector2 other) {
        return new Vector2(this.x - other.x, this.y - other.y);
    }

    public boolean isWithin(Vector2 upperLeft, Vector2 lowerRight) {
        return this.x >= upperLeft.x && this.x <= lowerRight.x &&
                this.y >= upperLeft.y && this.y <= lowerRight.y;
    }

    public Vector2 normalizeTo(Vector2 base, Vector2 target) {
        double ratioX = target.x / base.x;
        double ratioY = target.y / base.y;
        return new Vector2(x * ratioX, y * ratioY);
    }

    public Vector2 multiply(double scalar) {
        return new Vector2(x * scalar, y * scalar);
    }

    public Vector2 multiply(Vector2 other) {
        return new Vector2(this.x * other.x, this.y * other.y);
    }

    public Vector2 linearCombination(Vector2 base, Vector2 size) {
        return new Vector2(
                base.x + x * size.x,
                base.y + y * size.y
        );
    }

    public Vector2 divide(double scalar) {
        return new Vector2(x / scalar, y / scalar);
    }

    public Vector2 divide(Vector2 other) {
        return new Vector2(this.x / other.x, this.y / other.y);
    }

    public Vector2 divideTo(Vector2 target) {
        return new Vector2(target.x / this.x, target.y / this.y);
    }

    public Vector2 opposite() {
        return new Vector2(-x, -y);
    }

    public void setPaneSize(Pane pane) {
        pane.setMinSize(x, y);
        pane.setPrefSize(x, y);
        pane.setMaxSize(x, y);
    }

    public void setImageViewSize(ImageView imageView) {
        imageView.setFitWidth(x);
        imageView.setFitHeight(y);
    }

    public static Vector2 zero() {
        return new Vector2(0, 0);
    }
}


