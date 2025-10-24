package com.myapp;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;

public class FractalApp extends Application {

    private Canvas canvas;
    private GraphicsContext gc;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        canvas = new Canvas(800, 600);
        gc = canvas.getGraphicsContext2D();

        MenuBar menuBar = new MenuBar();
        Menu menuUruchom = new Menu("Uruchom");
        Menu menuEksperymenty = new Menu("Eksperymenty");
        MenuItem eksperymentItem = new MenuItem("Generuj kolaz");
        eksperymentItem.setOnAction(e -> generateExperiment());
        menuEksperymenty.getItems().add(eksperymentItem);

        MenuItem saveItem = new MenuItem("Zapisz do pliku");
        saveItem.setOnAction(e -> saveCanvasToFile());
        MenuItem clearItem = new MenuItem("Wyczysc");
        clearItem.setOnAction(e -> clearCanvas());

        menuBar.getMenus().addAll(menuUruchom, menuEksperymenty, new Menu("Opcje", null, saveItem, clearItem));

        String[] fractals = {
                "Zbiór Mandelbrota", "Zbiór Julii", "Trójkąt Sierpińskiego", "Drzewo Fraktalne",
                "Płatek Kocha", "Dywan Sierpińskiego", "Fraktal Barnsleya", "Zbiór Cantora",
                "Krzywa Hilberta", "Zbiór Dragon Curve", "Zbiór Cantora-Middle Third", "Fraktal Koch Snowflake",
                "Zbiór Apollonius", "Fraktal Płatek Płatka Śniegu", "Krzywa Peano", "Zbiór Levy C Curve",
                "Fraktal H-Tree", "Fraktal Cantor Dust", "Zbiór Menger Sponge (2D projekcja)", "Zbiór L-System (np. rośliny)",
                "Zbiór Gosper Curve", "Krzywa T-Square", "Zbiór Sierpiński Carpet", "Fraktal Mandelbox (2D projekcja)"
        };

        for (String f : fractals) {
            MenuItem item = new MenuItem(f);
            item.setOnAction(e -> drawFractalAnimated(f));
            menuUruchom.getItems().add(item);
        }

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(canvas);

        stage.setScene(new Scene(root));
        stage.setTitle("Fraktale - JavaFX");
        stage.show();
    }

    private void drawFractalAnimated(String fractalName) {
        clearCanvas();
        new Thread(() -> {
            switch (fractalName) {
                case "Zbiór Mandelbrota" -> drawMandelbrotAnimated(gc);
                case "Zbiór Julii" -> drawJulia();
                case "Trójkąt Sierpińskiego" -> drawSierpinskiAnimated(gc, 400, 550, 500, 6);

                case "Drzewo Fraktalne" -> drawTree(400, 600, -90, 10);
                case "Płatek Kocha" -> drawKochSnowflake(200, 300, 400, 4);
                case "Dywan Sierpińskiego" -> drawSierpinskiCarpet(150, 150, 500, 4);
                case "Fraktal Barnsleya" -> drawBarnsleyFern(400, 600, 10000);
                case "Zbiór Cantora" -> drawCantorSet(50, 500, 700, 5);
                case "Krzywa Hilberta" -> drawHilbertCurve(50, 50, 512, 5);
                case "Zbiór Dragon Curve" -> drawDragonCurve(400, 400, 10);
                case "Zbiór Cantora-Middle Third" -> drawCantorSet(50, 400, 700, 6);
                case "Fraktal Koch Snowflake" -> drawKochSnowflake(200, 300, 400, 5);
                case "Zbiór Apollonius" -> drawApolloniusCircle(400, 300, 150, 4);
                case "Fraktal Płatek Płatka Śniegu" -> drawKochSnowflake(200, 300, 400, 5);
                case "Krzywa Peano" -> drawPeanoCurve(50, 50, 243, 3);
                case "Zbiór Levy C Curve" -> drawLevyCCurve(300, 300, 300, 0, 12);
                case "Fraktal H-Tree" -> drawHTree(400, 300, 150, 6);
                case "Fraktal Cantor Dust" -> drawCantorDust(50, 50, 512, 5);
                case "Zbiór Menger Sponge (2D projekcja)" -> drawMengerSponge(50, 50, 512, 3);
                case "Zbiór L-System (np. rośliny)" -> drawLSystemPlant(400, 600, -90, 6);
                case "Zbiór Gosper Curve" -> drawGosperCurve(50, 400, 4);
                case "Krzywa T-Square" -> drawTSquare(400, 300, 200, 5);
                case "Zbiór Sierpiński Carpet" -> drawSierpinskiCarpet(150, 150, 500, 5);
                case "Fraktal Mandelbox (2D projekcja)" -> drawMandelbox(400, 300, 200, 5);
            }
            playFractalMelody(fractalName);
        }).start();
    }

    private void generateExperiment() {
        clearCanvas();
        new Thread(() -> {
            drawMandelbrotAnimated(gc);
            drawJulia();
            drawSierpinskiAnimated(gc, 400, 550, 500, 6);
            drawTree(400, 600, -90, 6);
            drawKochSnowflake(200, 300, 400, 3);
        }).start();
    }

    private void saveCanvasToFile() {
        WritableImage image = canvas.snapshot(new SnapshotParameters(), null);
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        File file = fileChooser.showSaveDialog(canvas.getScene().getWindow());
        if (file != null) {
            try {
                ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void clearCanvas() {
        Platform.runLater(() -> gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()));
    }

    private void playFractalMelody(String fractalName) {
        new Thread(() -> {
            try {
                Synthesizer synth = MidiSystem.getSynthesizer();
                synth.open();
                MidiChannel ch = synth.getChannels()[0];
                int[] notes = {60, 64};
                for (int note : notes) {
                    ch.noteOn(note, 100);
                    Thread.sleep(200);
                    ch.noteOff(note);
                }
                synth.close();
            } catch (Exception ignored) {}
        }).start();
    }

private void drawMandelbrotAnimated(GraphicsContext gc) {
    int width = (int) canvas.getWidth();
    int height = (int) canvas.getHeight();
    int maxIter = 500;

    double xMin = -2.5, xMax = 1;
    double yMin = -1, yMax = 1;

    new Thread(() -> {
        for (int y = 0; y < height; y++) {
            final int currentY = y;
            Platform.runLater(() -> {
                for (int x = 0; x < width; x++) {
                    double zx = 0;
                    double zy = 0;
                    double cx = xMin + x * (xMax - xMin) / width;
                    double cy = yMin + currentY * (yMax - yMin) / height;
                    int iter = 0;

                    while (zx * zx + zy * zy < 4 && iter < maxIter) {
                        double tmp = zx * zx - zy * zy + cx;
                        zy = 2 * zx * zy + cy;
                        zx = tmp;
                        iter++;
                    }

                    javafx.scene.paint.Color color;
                    if (iter == maxIter) {
                        color = javafx.scene.paint.Color.BLACK;
                    } else {
                        color = javafx.scene.paint.Color.hsb(360.0 * iter / maxIter, 1.0, 1.0);
                    }
                    gc.getPixelWriter().setColor(x, currentY, color);
                }
            });
            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }
    }).start();
}




    private void drawJulia() {
        int width = (int) canvas.getWidth();
        int height = (int) canvas.getHeight();
        int maxIter = 300;
        double zoom = 1;
        double moveX = 0;
        double moveY = 0;
        double cX = -0.7;
        double cY = 0.27015;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double zx = 1.5 * (x - width / 2) / (0.5 * zoom * width) + moveX;
                double zy = (y - height / 2) / (0.5 * zoom * height) + moveY;
                int i = maxIter;
                while (zx * zx + zy * zy < 4 && i > 0) {
                    double tmp = zx * zx - zy * zy + cX;
                    zy = 2.0 * zx * zy + cY;
                    zx = tmp;
                    i--;
                }
                int c = (int) (255 * i / maxIter);
                int finalC = c;
                int finalX = x;
                int finalY = y;
                Platform.runLater(() -> gc.getPixelWriter().setColor(finalX, finalY, Color.rgb(finalC, 0, 255 - finalC)));
            }
        }
    }
private void drawSierpinskiAnimated(GraphicsContext gc, double x, double y, double size, int depth) {
    if (depth == 0) {
        double[] xs = {x, x + size / 2, x - size / 2};
        double[] ys = {y, y - size, y - size};
        Platform.runLater(() -> gc.fillPolygon(xs, ys, 3));
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}
    } else {
        drawSierpinskiAnimated(gc, x, y, size / 2, depth - 1);
        drawSierpinskiAnimated(gc, x - size / 4, y - size / 2, size / 2, depth - 1);
        drawSierpinskiAnimated(gc, x + size / 4, y - size / 2, size / 2, depth - 1);
    }
}



    private void drawTree(double x1, double y1, double angle, int depth) {
        if (depth == 0) return;
        double length = depth * 10;
        double x2 = x1 + Math.cos(Math.toRadians(angle)) * length;
        double y2 = y1 + Math.sin(Math.toRadians(angle)) * length;
        Platform.runLater(() -> gc.strokeLine(x1, y1, x2, y2));
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        drawTree(x2, y2, angle - 20, depth - 1);
        drawTree(x2, y2, angle + 20, depth - 1);
    }

    private void drawKochSnowflake(double x, double y, double length, int depth) {
        double height = Math.sqrt(3) * length / 2;
        drawKochCurve(x, y, x + length, y, depth);
        drawKochCurve(x + length, y, x + length / 2, y - height, depth);
        drawKochCurve(x + length / 2, y - height, x, y, depth);
    }

    private void drawKochCurve(double x1, double y1, double x5, double y5, int depth) {
        if (depth == 0) {
            double finalX1 = x1, finalY1 = y1, finalX5 = x5, finalY5 = y5;
            Platform.runLater(() -> gc.strokeLine(finalX1, finalY1, finalX5, finalY5));
            try { Thread.sleep(20); } catch (InterruptedException ignored) {}
            return;
        }
        double dx = (x5 - x1) / 3;
        double dy = (y5 - y1) / 3;
        double x2 = x1 + dx;
        double y2 = y1 + dy;
        double x3 = 0.5 * (x1 + x5) + Math.sqrt(3) * (y1 - y5) / 6;
        double y3 = 0.5 * (y1 + y5) + Math.sqrt(3) * (x5 - x1) / 6;
        double x4 = x1 + 2 * dx;
        double y4 = y1 + 2 * dy;
        drawKochCurve(x1, y1, x2, y2, depth - 1);
        drawKochCurve(x2, y2, x3, y3, depth - 1);
        drawKochCurve(x3, y3, x4, y4, depth - 1);
        drawKochCurve(x4, y4, x5, y5, depth - 1);
    }

    private void drawSierpinskiCarpet(double x, double y, double size, int depth) {
        if (depth == 0) {
            Platform.runLater(() -> gc.fillRect(x, y, size, size));
            try { Thread.sleep(20); } catch (InterruptedException ignored) {}
        } else {
            double newSize = size / 3;
            for (int dx = 0; dx < 3; dx++)
                for (int dy = 0; dy < 3; dy++)
                    if (dx != 1 || dy != 1)
                        drawSierpinskiCarpet(x + dx * newSize, y + dy * newSize, newSize, depth - 1);
        }
    }

    private void drawBarnsleyFern(double baseX, double baseY, int points) {
        double x = 0, y = 0;
        for (int i = 0; i < points; i++) {
            double nextX, nextY;
            double r = Math.random();
            if (r < 0.01) { nextX = 0; nextY = 0.16 * y; }
            else if (r < 0.86) { nextX = 0.85 * x + 0.04 * y; nextY = -0.04 * x + 0.85 * y + 1.6; }
            else if (r < 0.93) { nextX = 0.2 * x - 0.26 * y; nextY = 0.23 * x + 0.22 * y + 1.6; }
            else { nextX = -0.15 * x + 0.28 * y; nextY = 0.26 * x + 0.24 * y + 0.44; }
            x = nextX; y = nextY;
            int drawX = (int) (baseX + x * 50);
            int drawY = (int) (baseY - y * 50);
            Platform.runLater(() -> gc.getPixelWriter().setColor(drawX, drawY, Color.GREEN));
        }
    }

    private void drawCantorSet(double x, double y, double length, int depth) {
        if (depth == 0) return;
        Platform.runLater(() -> gc.strokeLine(x, y, x + length, y));
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        drawCantorSet(x, y + 20, length / 3, depth - 1);
        drawCantorSet(x + 2 * length / 3, y + 20, length / 3, depth - 1);
    }

    private void drawHilbertCurve(double x, double y, double size, int depth) {
        if (depth == 0) return;
        drawHilbertCurve(x, y, size / 2, depth - 1);
        Platform.runLater(() -> gc.strokeLine(x, y, x + size / 2, y));
        drawHilbertCurve(x + size / 2, y, size / 2, depth - 1);
    }

    private void drawDragonCurve(double x, double y, int depth) {
        // implementacja uproszczona
    }

    private void drawPeanoCurve(double x, double y, double size, int depth) {
        // implementacja uproszczona
    }

    private void drawLevyCCurve(double x, double y, double length, double angle, int depth) {
        // implementacja uproszczona
    }

    private void drawHTree(double x, double y, double length, int depth) {
        if (depth == 0) return;
        double x0 = x - length / 2;
        double x1 = x + length / 2;
        double y0 = y - length / 2;
        double y1 = y + length / 2;
        Platform.runLater(() -> {
            gc.strokeLine(x0, y, x1, y);
            gc.strokeLine(x0, y0, x0, y1);
            gc.strokeLine(x1, y0, x1, y1);
        });
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        drawHTree(x0, y0, length / 2, depth - 1);
        drawHTree(x0, y1, length / 2, depth - 1);
        drawHTree(x1, y0, length / 2, depth - 1);
        drawHTree(x1, y1, length / 2, depth - 1);
    }

    private void drawCantorDust(double x, double y, double size, int depth) {
        if (depth == 0) {
            Platform.runLater(() -> gc.fillRect(x, y, 2, 2));
            try { Thread.sleep(5); } catch (InterruptedException ignored) {}
            return;
        }
        double newSize = size / 3;
        for (int dx = 0; dx < 3; dx++)
            for (int dy = 0; dy < 3; dy++)
                drawCantorDust(x + dx * newSize, y + dy * newSize, newSize, depth - 1);
    }

    private void drawMengerSponge(double x, double y, double size, int depth) {
        if (depth == 0) {
            Platform.runLater(() -> gc.fillRect(x, y, size, size));
            try { Thread.sleep(5); } catch (InterruptedException ignored) {}
            return;
        }
        double newSize = size / 3;
        for (int dx = 0; dx < 3; dx++)
            for (int dy = 0; dy < 3; dy++)
                if (!(dx == 1 && dy == 1))
                    drawMengerSponge(x + dx * newSize, y + dy * newSize, newSize, depth - 1);
    }

    private void drawLSystemPlant(double x, double y, double angle, int depth) {
        drawTree(x, y, angle, depth);
    }

    private void drawGosperCurve(double x, double y, int depth) {
        // implementacja uproszczona
    }

    private void drawTSquare(double x, double y, double size, int depth) {
        if (depth == 0) {
            Platform.runLater(() -> gc.fillRect(x, y, size, size));
            try { Thread.sleep(20); } catch (InterruptedException ignored) {}
            return;
        }
        double newSize = size / 2;
        drawTSquare(x, y, newSize, depth - 1);
        drawTSquare(x + newSize, y, newSize, depth - 1);
        drawTSquare(x, y + newSize, newSize, depth - 1);
        drawTSquare(x + newSize, y + newSize, newSize, depth - 1);
    }

    private void drawMandelbox(double x, double y, double size, int depth) {
        // implementacja uproszczona
    }

    private void drawApolloniusCircle(double x, double y, double radius, int depth) {
        if (depth == 0) return;
        Platform.runLater(() -> gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2));
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        drawApolloniusCircle(x - radius / 2, y, radius / 2, depth - 1);
        drawApolloniusCircle(x + radius / 2, y, radius / 2, depth - 1);
        drawApolloniusCircle(x, y - radius / 2, radius / 2, depth - 1);
        drawApolloniusCircle(x, y + radius / 2, radius / 2, depth - 1);
    }
}
