public class Knight extends Piece {
    private String[][] board;
    private final int boardSize = 8;

    public Knight(int row, int col, int color, PieceType type){
        super(row, col, color, type);
        this.board = new String[boardSize][boardSize];
        System.out.println("Made a Knight");
    }

    @Override
    protected int[][] legalMoves(){
        checkMoves();
        return getLegalMoves();
    }

    @Override
    protected void checkMoves(){
        final int top = 8;
        final int bottom = 0;

        final int longPartOfL = 2;
        final int shortPartOfL = 1;
        final int thisCol = super.col;
        final int thisRow = super.row;
        // up left L
        if (thisRow + longPartOfL < top && thisCol - shortPartOfL  >= bottom){
            pieceLegalMoves(thisRow + longPartOfL, thisCol - shortPartOfL, board);
        }
        // up right L
        if (thisRow + longPartOfL < top && thisCol + shortPartOfL  < top){
            pieceLegalMoves(thisRow + longPartOfL, thisCol + shortPartOfL, board);
        }

        // down left L
        if (thisRow - longPartOfL >= bottom && thisCol - shortPartOfL  >= bottom){
            pieceLegalMoves(thisRow - longPartOfL, thisCol - shortPartOfL, board);
        }
        // down right L
        if (thisRow - longPartOfL >= bottom && thisCol + shortPartOfL  < top){
            pieceLegalMoves(thisRow - longPartOfL, thisCol + shortPartOfL, board);
        }

        // up side left L
        if (thisRow + shortPartOfL < top && thisCol - longPartOfL  >= bottom){
            pieceLegalMoves(thisRow + shortPartOfL, thisCol - longPartOfL, board);
        }
        // up side right L
        if (thisRow + shortPartOfL < top && thisCol + longPartOfL  < top){
            pieceLegalMoves(thisRow + shortPartOfL, thisCol + longPartOfL, board);
        }

        // down side left L
        if (thisRow - shortPartOfL >= bottom && thisCol - longPartOfL  >= bottom){
            pieceLegalMoves(thisRow - shortPartOfL, thisCol - longPartOfL, board);
        }
        // down side right L
        if (thisRow - shortPartOfL >= bottom && thisCol + longPartOfL < top){
            pieceLegalMoves(thisRow - shortPartOfL, thisCol + longPartOfL, board);
        }
    }
}
