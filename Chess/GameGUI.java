import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.Group;

import javafx.scene.text.*;
import javafx.animation.AnimationTimer;
import javafx.scene.image.Image;
public class GameGUI extends Application{
    private String endScreen = "Game Over";
    private Font font = new Font("Arial", 40);
    private boolean gameOver = false;
    final double Scale = 0.70;
    GameLoop game = new GameLoop();
    private Mouse mouse = new Mouse();
    ChessBoard chessBoard = new ChessBoard();
    final int boardSize = 8;
    final int white = 0, black = 1;
    private boolean hasClicked = false;
    private double spriteSheetY = 0, spriteSheetX = 0;
    Image spriteSheet = new Image("chess Sprite Sheet.png");

    class Vector2 {
        double X, Y;
        public Vector2(double X, double Y) {
            this.X = X;
            this.Y = Y;
        }
    }

    @Override
    public void start(Stage game) {
        game.setResizable(false);
        game.setTitle("Chess");
        Group root = new Group();
        Canvas canvas = new Canvas(900 * Scale, 900 * Scale);
        Scene scene = new Scene(root);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFont(font);
        root.getChildren().add(canvas);
        game.setScene(scene);
        game.show();
        frame(gc, scene);
    }

    public void renderBoard(GraphicsContext gc) {
        final double WIDTH = 100 * Scale, HEIGHT = 100 * Scale;
        final double white = 1, green = 0;
        int tileColor = 0, nextLineColor = 1 ; // white = 0, green = 1
        gc.setFill(Color.AQUAMARINE);
        gc.fillRect(0,0,900,900);
        for (int y = 0; y < boardSize; y++) {
            for (int x = 0; x < boardSize; x++) {
                switch (tileColor) {
                    case (int) green -> gc.setFill(Color.WHITE);
                    case (int) white -> gc.setFill(Color.LIMEGREEN);
                }
                gc.fillRect((50* Scale + (x*100* Scale)), (50* Scale + (y*100* Scale)), WIDTH, HEIGHT);                
                nextLineColor = tileColor;
                tileColor++;
                tileColor%=2;
            }
            tileColor = nextLineColor;
        }
    }

    private void renderPieces(GraphicsContext gc) {
        final double WIDTH = 100 , HEIGHT = 100;
        final int boardSize = 7;
        for (int row = 0; row <= boardSize; row++) {
            for (int col = 0; col <= boardSize; col++) {
                if (ChessBoard.chessPiecesLocation[row][col] == null) {
                    continue;
                }
                int r = boardSize - row, c = boardSize - col;
                double X = 50 + (r * 100), Y = 50 + (c * 100);
                getSpriteSheet(row, col);
                gc.drawImage(spriteSheet, spriteSheetX, spriteSheetY, WIDTH, HEIGHT, Y* Scale, X* Scale, WIDTH* Scale, HEIGHT* Scale);
            }
        }
    }

    private void renderGameOver(GraphicsContext gc, Scene scene) {
        final int WIDTH = 400, HEIGHT = 400;        
        Vector2 center;
        gc.setFont(font);

        gc.setFill(Color.rgb(128,114,127,0.5));
        gc.fillRect(250 * Scale, 250 * Scale, WIDTH * Scale, HEIGHT * Scale);
        gc.setFill(Color.BLACK);
        center = getCenteredTextCoords(endScreen);
        gc.fillText(endScreen, center.X, center.Y - 65);
        center = getCenteredTextCoords("Play Again");
        gc.fillText("Play Again", center.X, center.Y + 50);
        resetButton(scene);
    }

    private Vector2 getCenteredTextCoords(String word) {
        final double windowSize = 900 * Scale;
        Text text = new Text(word);
        text.setFont(font);
        double textWidth = text.getLayoutBounds().getWidth(), textHeight = text.getLayoutBounds().getHeight();
        double X = (windowSize - textWidth) /2, Y = (windowSize + textHeight) /2;
        return new Vector2(X, Y);
    }

    private void getSpriteSheet(int row, int col) {
        switch (ChessBoard.chessPiecesLocation[row][col].color) {
            case white -> spriteSheetY = 0;
            case black -> spriteSheetY = 100;
        }
        switch (ChessBoard.chessPiecesLocation[row][col].type) {
            case Rook -> spriteSheetX = 0;
            case Knight -> spriteSheetX = 100;
            case Bishop -> spriteSheetX = 200;
            case Queen -> spriteSheetX = 300;
            case Pawn -> spriteSheetX = 400;
            case King -> spriteSheetX = 500;
        }
    }

    private void resetButton(Scene scene) {
         scene.setOnMouseClicked(event -> {
            if (mouse.mouseX > 250 * Scale && mouse.mouseX < 650 * Scale) {
                resetGame();
            }
         });
    }

    private void frame(GraphicsContext gc, Scene scene) {
        GameLoop gamelogic = new GameLoop();
        Coordinate startingCoords = new Coordinate(), endingCoords = new Coordinate();
        AnimationTimer timer = new AnimationTimer() {
            public void handle(long now) {
                renderBoard(gc);
                renderPieces(gc);
                if (gameOver) {
                    renderGameOver(gc, scene);
                }

                updateMouse(scene);
                if (getInput(scene, startingCoords, endingCoords) && !gameOver) {
                    switch (gamelogic.gameUpdate(startingCoords.row, startingCoords.col, endingCoords.row, endingCoords.col)) {
                        case CheckMate -> {
                            System.out.println("Checkmate");
                            gameOver = true;
                            switch (GameLoop.playerTurn) {
                                case white -> endScreen = "Black Wins";
                                case black -> endScreen = "White Wins";
                            }
                        }
                        case Draw -> {
                            System.out.println("Draw!");
                            gameOver = true;
                            endScreen = "Draw";
                        }
                        case Safe -> {}
                        default -> {
                            startingCoords.reset();
                            endingCoords.reset();
                        }
                    }
                }
            }
        };
        timer.start();
    }

    private void resetGame() {
        gameOver = false;
        ChessBoard.resetGame();
    }
    
    class Mouse {
        double mouseX, mouseY;
    }
    
    private boolean getInput(Scene scene, Coordinate startingcoords, Coordinate endingCoords) {
        final int invalid = -1;
        if (!startingcoords.hasMove) {
            if (onClick(scene, startingcoords)) {
                startingcoords.hasMove = true;
            }
            return false;
        }
        else if (!endingCoords.hasMove) {
            if (onClick(scene, endingCoords)) {
                endingCoords.hasMove = true;
            }
            return false;
        }
        if (startingcoords.row == invalid || startingcoords.col == invalid) {
            //System.out.println("Invalid start");
            startingcoords.hasMove = false;
            endingCoords.hasMove = false;
        }
        if (endingCoords.row == invalid || endingCoords.col == invalid) {
            //System.out.println("Invalid end");
            endingCoords.hasMove = false;
            startingcoords.hasMove = false;
        }
        return true;
    }
            
    private void updateMouse(Scene scene) {
        scene.setOnMouseMoved(event-> {
            mouse.mouseX = event.getX();
            mouse.mouseY = event.getY();
        });
    }

    private boolean onClick(Scene scene, Coordinate coordinate) {
        scene.setOnMouseClicked(event-> {
            hasClicked = true;
            getCoordinates(coordinate);
            //System.out.println("Row " + coordinate.row + ", Col " + coordinate.col);
        });

        if (hasClicked) {
            hasClicked = false;
            return true;
        }
        return false;
    }

    class Coordinate {
        int row, col;
        boolean hasMove = false;
        public void reset() {
            row = -1;
            col = -1;
            hasMove = false;
        }
    }

    private void getCoordinates(Coordinate coordinate) {
        final int invalid = -1;
        final double gridSize = 900 * Scale;
        final double squareSize = 100 * Scale;
        final int amountOfCols = 7;
        for (double x = 50* Scale, col = 0; x < gridSize; x+= squareSize, col++) {
            for (double y = 50* Scale, row = 0; y < gridSize; y+= squareSize, row++) {
                int mouseX = (int) mouse.mouseX, mouseY = (int) mouse.mouseY;
                if (mouseX > 850 * Scale || mouseX < 50 * Scale|| mouseY > 850 * Scale|| mouseY < 50 * Scale) {
                    continue;
                }
                if (mouseX <= x + squareSize && mouseX >= x && mouseY <= y + squareSize && mouseY >= y) {
                    coordinate.row = amountOfCols - (int) row;
                    coordinate.col = amountOfCols - (int) col;
                    return;
                }
            }
        }
        coordinate.row = invalid;
        coordinate.col = invalid;
    }

    public static void main(String[] args) {
        launch();
    }
}