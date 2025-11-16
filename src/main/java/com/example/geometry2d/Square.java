package com.example.geometry2d;

import javafx.scene.paint.Color;

public class Square extends Rectangle {
    
    public Square(double x, double y, double side, Color color, int zOrder) {
        super(x, y, side, side, color, zOrder);
    }
    
    public double getSide() {
        return getWidth();
    }
    
    public void setSide(double side) {
        setWidth(side);
        setHeight(side);
    }
}