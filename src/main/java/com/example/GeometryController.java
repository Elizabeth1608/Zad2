package com.example;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import com.example.geometry2d.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GeometryController {
    
    @FXML
    private Canvas canvas;
    
    @FXML
    private Label infoLabel;
    
    @FXML
    private Label mouseLabel;
    
    private GraphicsContext gc;
    private Random random = new Random();
    private List<Figure> figures = new ArrayList<>();
    private AtomicInteger zCounter = new AtomicInteger(0);
    
    // Переменные для перетаскивания
    private Figure draggedFigure = null;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;
    
    @FXML
    public void initialize() {
        gc = canvas.getGraphicsContext2D();
        clearCanvas();
    }
    
    @FXML
    public void drawCircle() {
        double x = random.nextDouble() * (canvas.getWidth() - 100) + 50;
        double y = random.nextDouble() * (canvas.getHeight() - 100) + 50;
        double radius = random.nextDouble() * 40 + 20;
        Color color = getRandomColor();
        
        Circle circle = new Circle(x, y, radius, color, zCounter.getAndIncrement());
        figures.add(circle);
        redrawAllFigures();
        
        updateInfo("Круг", circle);
    }
    
    @FXML
    public void drawRectangle() {
        double x = random.nextDouble() * (canvas.getWidth() - 150);
        double y = random.nextDouble() * (canvas.getHeight() - 100);
        double width = random.nextDouble() * 80 + 40;
        double height = random.nextDouble() * 80 + 40;
        Color color = getRandomColor();
        
        Rectangle rectangle = new Rectangle(x, y, width, height, color, zCounter.getAndIncrement());
        figures.add(rectangle);
        redrawAllFigures();
        
        updateInfo("Прямоугольник", rectangle);
    }
    
    @FXML
    public void drawSquare() {
        double x = random.nextDouble() * (canvas.getWidth() - 100);
        double y = random.nextDouble() * (canvas.getHeight() - 100);
        double side = random.nextDouble() * 60 + 30;
        Color color = getRandomColor();
        
        Square square = new Square(x, y, side, color, zCounter.getAndIncrement());
        figures.add(square);
        redrawAllFigures();
        
        updateInfo("Квадрат", square);
    }
    
    @FXML
    public void drawTriangle() {
        double x = random.nextDouble() * (canvas.getWidth() - 100) + 50;
        double y = random.nextDouble() * (canvas.getHeight() - 100) + 50;
        double side = random.nextDouble() * 60 + 30;
        Color color = getRandomColor();
        
        Triangle triangle = new Triangle(x, y, side, color, zCounter.getAndIncrement());
        figures.add(triangle);
        redrawAllFigures();
        
        updateInfo("Треугольник", triangle);
    }
    
    @FXML
    public void clearCanvas() {
        figures.clear();
        zCounter.set(0);
        redrawAllFigures();
        infoLabel.setText("Холст Очищен!");
    }
    
    // Обработчики событий мыши
    @FXML
    public void handleMousePressed(MouseEvent event) {
        double mouseX = event.getX();
        double mouseY = event.getY();
        
        // Находим фигуру с наибольшим zOrder (верхнюю) под курсором
        Figure clickedFigure = findTopFigureAt(mouseX, mouseY);
        
        if (clickedFigure != null) {
            if (event.isPrimaryButtonDown()) {
                // Левая кнопка - начало перетаскивания
                draggedFigure = clickedFigure;
                dragOffsetX = mouseX - clickedFigure.getX();
                dragOffsetY = mouseY - clickedFigure.getY();
                
                // Поднимаем фигуру на верхний план
                bringToFront(clickedFigure);
                
                infoLabel.setText("Захват: " + getFigureType(clickedFigure));
            } else if (event.isSecondaryButtonDown()) {
                // Правая кнопка - изменение цвета
                clickedFigure.setColor(getRandomColor());
                redrawAllFigures();
                updateInfo(getFigureType(clickedFigure), clickedFigure);
            }
        }
    }
    
    @FXML
    public void handleMouseDragged(MouseEvent event) {
        if (draggedFigure != null && event.isPrimaryButtonDown()) {
            double newX = event.getX() - dragOffsetX;
            double newY = event.getY() - dragOffsetY;
            
            // Ограничиваем перемещение в пределах холста
            newX = Math.max(0, Math.min(newX, canvas.getWidth() - getFigureWidth(draggedFigure)));
            newY = Math.max(0, Math.min(newY, canvas.getHeight() - getFigureHeight(draggedFigure)));
            
            draggedFigure.setX(newX);
            draggedFigure.setY(newY);
            
            redrawAllFigures();
        }
    }
    
    @FXML
    public void handleMouseReleased(MouseEvent event) {
        if (draggedFigure != null) {
            updateInfo(getFigureType(draggedFigure), draggedFigure);
            draggedFigure = null;
        }
    }
    
    @FXML
    public void handleMouseMoved(MouseEvent event) {
        mouseLabel.setText(String.format("Позиция мыши: (%.1f, %.1f)", 
            event.getX(), event.getY()));
    }
    
    private Figure findTopFigureAt(double x, double y) {
        // Ищем фигуры с наибольшим zOrder (верхние)
        return figures.stream()
                .filter(figure -> figure.contains(x, y))
                .max(Comparator.comparingInt(Figure::getZOrder))
                .orElse(null);
    }
    
    private void bringToFront(Figure figure) {
        figure.setZOrder(zCounter.getAndIncrement());
        // Перерисовываем для обновления порядка
        redrawAllFigures();
    }
    
    private void redrawAllFigures() {
        // Очищаем холст
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Сортируем фигуры по zOrder и рисуем
        figures.stream()
                .sorted(Comparator.comparingInt(Figure::getZOrder))
                .forEach(figure -> figure.draw(gc));
    }
    
    private double getFigureWidth(Figure figure) {
        if (figure instanceof Circle) {
            return ((Circle) figure).getRadius() * 2;
        } else if (figure instanceof Rectangle) {
            return ((Rectangle) figure).getWidth();
        } else if (figure instanceof Triangle) {
            return ((Triangle) figure).getSide();
        }
        return 0;
    }
    
    private double getFigureHeight(Figure figure) {
        if (figure instanceof Circle) {
            return ((Circle) figure).getRadius() * 2;
        } else if (figure instanceof Rectangle) {
            return ((Rectangle) figure).getHeight();
        } else if (figure instanceof Triangle) {
            return ((Triangle) figure).getSide() * Math.sqrt(3) / 2;
        }
        return 0;
    }
    
    private String getFigureType(Figure figure) {
        if (figure instanceof Circle) return "Круг";
        if (figure instanceof Rectangle) return "Прямоугольник";
        if (figure instanceof Square) return "Квадрат";
        if (figure instanceof Triangle) return "Треугольник";
        return "Неизвестный";
    }
    
    private Color getRandomColor() {
        return Color.color(
            random.nextDouble(),
            random.nextDouble(),
            random.nextDouble(),
            0.7 + random.nextDouble() * 0.3
        );
    }
    
    private void updateInfo(String figureType, Figure figure) {
        String info = String.format("%s: Область=%.2f, Пириметр=%.2f, Позиция=(%.1f,%.1f), Z-Порядок=%d",
            figureType,
            figure.getArea(),
            figure.getPerimeter(),
            figure.getX(),
            figure.getY(),
            figure.getZOrder()
        );
        infoLabel.setText(info);
    }
}