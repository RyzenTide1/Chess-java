public class Rook extends Piece {
    private final int boardSize = 8;
    private String[][] board;
    
    public Rook(int row, int col, int color, PieceType type){
        super(row, col, color, type);
        this.board = new String[boardSize][boardSize];
        System.out.println("Made Rook");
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
        final int thisCol = super.col;
        final int thisRow = super.row;
        //vertical checks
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
        //horizontal Checks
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
    }
}