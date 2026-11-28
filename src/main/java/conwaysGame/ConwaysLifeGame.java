package conwaysGame;

import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class ConwaysLifeGame extends Application{
    int rows = 100;
    int columns = 100;
    int sizeOfSquare = 10;
    double timePerStep = 0.5;
    byte[][] grid = new byte[rows][columns];
    List<int[]> directions = List.of(new int[]{1,0},new int[]{1,1}, new int[]{0,1}, new int[]{-1,1}, new int[]{-1,0}, new int[]{-1,-1}, new int[]{0,-1}, new int[]{1,-1});
    boolean started = false;
    boolean[][] createdInDrag = new boolean[rows][columns];

    @Override 
    public void start(Stage stage){

        Canvas canvas = new Canvas(rows*sizeOfSquare, columns*sizeOfSquare);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Button clear = new Button();
        clear.setText("Clear");
        clear.setOnAction(event -> {
            for (int row = 0; row < rows; row++){
                for (int column = 0;column < columns; column++){
                    grid[row][column] = (byte)00000000;
                }
            }
            drawGrid(grid, gc, sizeOfSquare);
        });

        drawGrid(grid, gc, sizeOfSquare);

        canvas.setOnMouseClicked(event -> {
            int x = (int)(event.getX()/sizeOfSquare);
            int y = (int)(event.getY()/sizeOfSquare);
            grid[(int)y][(int)x] ^= (CellProperties.ALIVE.getValue());
            drawGrid(grid, gc, sizeOfSquare);
        });

        canvas.setOnDragEntered(event -> {
            createdInDrag = new boolean[grid.length][grid[0].length];
        });

        canvas.setOnMouseDragged(event -> {
            int x = (int)(event.getX()/sizeOfSquare);
            int y = (int)(event.getY()/sizeOfSquare);
            if (createdInDrag[y][x]){
                return;
            }
            createdInDrag[y][x] = true;
            grid[(int)y][(int)x] ^= CellProperties.ALIVE.getValue();
            drawGrid(grid, gc, sizeOfSquare);
        });        

        AnimationTimer timer = new AnimationTimer() {
            public double previousTime = 0;
            private double accumulatedTime = 0;

            @Override 
            public void handle(long now){
                if (!started){
                    previousTime = 0;
                    accumulatedTime = 0;
                }

                if (previousTime == 0){
                    previousTime = now;
                    return;
                }
                double deltaTime = (now - previousTime)/1_000_000_000.0;
                previousTime = now;
                accumulatedTime += deltaTime;

                while (accumulatedTime >= timePerStep){
                    grid = update(grid);
                    accumulatedTime -= timePerStep;

                    drawGrid(grid, gc, sizeOfSquare);
                }
            }

            public void resetTime(){
                previousTime = 0;
                accumulatedTime = 0;
            }
        };
        Button startStop = new Button();
        startStop.setText("Start");
        startStop.setOnAction(event -> {
            started = !started;
            if (started){
                startStop.setText("Stop");
                timer.start();
            }
            else {
                startStop.setText("Start");
                timer.stop();      
            }            
        });

        Button oneStep = new Button();
        oneStep.setText("Advance +1");
        oneStep.setOnAction(event -> {
            grid = update(grid);
            drawGrid(grid, gc, sizeOfSquare);
        });

        HBox hbox = new HBox(clear, startStop, oneStep);

        BorderPane root = new BorderPane();
        root.setTop(hbox);
        root.setCenter(canvas);
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.show();

    }

    public byte[][] update(byte[][] grid){
        byte[][] newGrid = new byte[grid.length][grid[0].length];
        return conwaysBase(grid, newGrid);
    }

    public byte[][] conwaysBase(byte[][]grid, byte[][] newGrid){
        for(int row = 0; row < grid.length; row++){
            for(int column = 0; column < grid[0].length; column++){
                int neighbors = getNeighbors(grid, row, column);
                boolean alive = (grid[row][column] & CellProperties.ALIVE.getValue()) != 0;
                if((alive && neighbors == 2) || neighbors == 3)
                    newGrid[row][column] ^= CellProperties.ALIVE.getValue();
            }
        }
        for (int row = 0; row < grid.length; row++){
            System.arraycopy(newGrid[row], 0, grid[row], 0, grid[0].length);
        }
        return newGrid;        
    }

    public int getNeighbors(byte[][] grid, int row, int column){
        int neighbors = 0;
        for (int[] direction : directions){
            int neighborRow = direction[0] + row;
            int neighborColumn = direction[1] + column;
            
            if (isInBounds(grid, neighborRow, neighborColumn)){
                neighbors += (grid[neighborRow][neighborColumn] & CellProperties.ALIVE.getValue()) != 0 ? 1 : 0;
            }
        }

        return neighbors;
    }

    public boolean isInBounds(byte[][] grid, int neighborRow, int neighborColumn){
        boolean isInBounds = true;
        if (neighborRow < 0 || neighborRow > grid.length - 1){
            isInBounds = false;
        }
        if (neighborColumn < 0 || neighborColumn > grid[0].length - 1){
            isInBounds = false;
        }


        return isInBounds;
    }

    public void drawGrid(byte[][] grid, GraphicsContext gc, int sizeOfSquare){
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, sizeOfSquare*rows, sizeOfSquare*columns);

        for (int row = 0; row < grid.length; row++){
            for (int column = 0; column < grid[0].length; column++){
                if((grid[row][column] & CellProperties.ALIVE.getValue()) != 0){
                    gc.setFill(Color.BLACK);
                    gc.fillRect(column*sizeOfSquare, row*sizeOfSquare, sizeOfSquare, sizeOfSquare);
                }
            }
        }

        gc.setStroke(Color.GRAY);
        for (int row = 0; row <= rows; row++){
            gc.strokeLine(0, row*sizeOfSquare, columns*sizeOfSquare, row*sizeOfSquare);
        }
        for (int column = 0; column <= columns; column++){
            gc.strokeLine(column*sizeOfSquare, 0, column*sizeOfSquare, rows*sizeOfSquare);
        }        
        
    }
    public static void main(String[] args) {
        launch(args);
    }
}
