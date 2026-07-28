public class Bishop extends Piece {
    private final int boardSize = 8;
    private String[][] board;

    Bishop(int row, int col, int color, PieceType type){
        super(row, col, color, type);
        this.board = new String[boardSize][boardSize];
        System.out.println("Made a Bishop");
    }
    @Override
    protected int[][] legalMoves(){
        checkMoves(); 
        return super.getLegalMoves();
    }

    @Override
    protected void checkMoves(){
        final int top = 8;
        final int bottom = 0;
        final int thisCol = super.col;
        final int thisRow = super.row;
        //diagonal Right Checks
        for (int row = thisRow -1, col = thisCol -1; row >= bottom && col >= bottom; row--, col--){
            if (pieceLegalMoves(row, col, board)){
                break;
            }
        }
        for (int row = thisRow +1, col = thisCol +1; row < top && col < top; row++, col++){
            if (pieceLegalMoves(row, col, board)){
                break;
            }
        }
        // diagonal Left Checks
        for (int row = thisRow -1, col = thisCol +1; row >= bottom && col < top; row--, col++){
            if (pieceLegalMoves(row, col, board)){
                break;
            }
        }
        for (int row = thisRow +1, col = thisCol -1; row < top && col >= bottom; row++, col--){
            if (pieceLegalMoves(row, col, board)){
                break;
            }
        }
    }
}
