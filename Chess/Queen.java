public class Queen extends Piece{
    private String[][] board;
    private final int boardSize = 8;

    public Queen(int row, int col, int color, PieceType type){
        super(row, col, color, type);
        this.board = new String[boardSize][boardSize];
        System.out.println("Made a Queen");
    }

    @Override
    int[][] legalMoves() {
        checkMoves();
        return super.getLegalMoves();
    }

    @Override
    protected void checkMoves(){
        final int top = 8;
        final int bottom = 0;
        final int thisCol = super.col;
        final int thisRow = super.row;
        //Stright Checks
        for (int row = thisRow -1; row >= bottom; row--){
            if (pieceLegalMoves(row, thisCol, board)){
                break;
            }
        }
        for (int row = thisRow +1; row < top; row++){ 
            if (pieceLegalMoves(row, thisCol, board)){
                break;
            }
        }
        for (int col = thisCol -1; col >= bottom; col--){
            if (pieceLegalMoves(thisRow, col, board)){
                break;
            }
        }
        for (int col = thisCol +1; col < top; col++){ 
            if (pieceLegalMoves(thisRow, col, board)){
                break;
            }
        }
        //Diagonal Checks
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
