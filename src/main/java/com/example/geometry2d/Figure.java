package com.example.geometry2d;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Figure {
    protected double x;
    protected double y;
    protected Color color;
    protected int zOrder; // Порядок наложения
    
    public Figure(double x, double y, Color color, int zOrder) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.zOrder = zOrder;
    }
    
    public abstract void draw(GraphicsContext gc);
    public abstract double getArea();
    public abstract double getPerimeter();
    public abstract boolean contains(double pointX, double pointY);
    
    // Геттеры и сеттеры
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    
    public int getZOrder() { return zOrder; }
    public void setZOrder(int zOrder) { this.zOrder = zOrder; }
}