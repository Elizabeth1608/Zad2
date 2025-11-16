package com.example.geometry2d;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Triangle extends Figure {
    private double side;
    
    public Triangle(double x, double y, double side, Color color, int zOrder) {
        super(x, y, color, zOrder);
        this.side = side;
    }
    
    @Override
    public void draw(GraphicsContext gc) {
        double height = side * Math.sqrt(3) / 2;
        
        double[] xPoints = {x, x - side/2, x + side/2};
        double[] yPoints = {y - height/2, y + height/2, y + height/2};
        
        gc.setFill(color);
        gc.fillPolygon(xPoints, yPoints, 3);
        
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokePolygon(xPoints, yPoints, 3);
    }
    
    @Override
    public double getArea() {
        return (side * side * Math.sqrt(3)) / 4;
    }
    
    @Override
    public double getPerimeter() {
        return side * 3;
    }
    
    @Override
    public boolean contains(double pointX, double pointY) {
        double height = side * Math.sqrt(3) / 2;
        double[] xPoints = {x, x - side/2, x + side/2};
        double[] yPoints = {y - height/2, y + height/2, y + height/2};
        
        return pointInTriangle(pointX, pointY, xPoints[0], yPoints[0], 
                              xPoints[1], yPoints[1], xPoints[2], yPoints[2]);
    }
    
    private boolean pointInTriangle(double px, double py, double x1, double y1, 
                                  double x2, double y2, double x3, double y3) {
        double area = 0.5 * (-y2 * x3 + y1 * (-x2 + x3) + x1 * (y2 - y3) + x2 * y3);
        double s = 1 / (2 * area) * (y1 * x3 - x1 * y3 + (y3 - y1) * px + (x1 - x3) * py);
        double t = 1 / (2 * area) * (x1 * y2 - y1 * x2 + (y1 - y2) * px + (x2 - x1) * py);
        return s > 0 && t > 0 && (1 - s - t) > 0;
    }
    
    public double getSide() { return side; }
    public void setSide(double side) { this.side = side; }
}