public abstract class Piece {
    public PieceType type;
    public static int whiteKingRow, whiteKingCol;
    public static int blackKingRow, blackKingCol;
    protected ChessBoard chessBoard;
    public final int allowed = 1, invalid = 0;
    private static final int boardSize = 8;
    protected static boolean oneLegalMove = false;
    public boolean hasMoved = false;
    protected int row, col;
    protected final int color, white = 0, black = 1; // 0 for white, 1 for black
    protected int[][] allowedMoves = new int[ChessBoard.everyRow][ChessBoard.everyCol]; //0 for not allowed, 1 for allowed

    public Piece(int row, int col, int color, PieceType type) {
        this.row = row;
        this.col = col;
        this.color = color;
        this.type = type;
    }
    //abstract 
    abstract int[][] legalMoves();
    abstract void checkMoves();

    public int[][] getLegalMoves() {
        int[][] copy = new int[allowedMoves.length][];
        for (int i = 0; i < copy.length; i++){
            copy[i] = allowedMoves[i].clone();
        }
        return copy;
    }

    public void printAllowedMoves() {
        for (int r = boardSize -1; r >= 0; r--) {
            for (int c = boardSize - 1; c >= 0; c--) {
                System.out.print(allowedMoves[r][c] + " ");
            }
            System.out.println();
        }
    }

    protected boolean pieceLegalMoves(int row, int col, String[][] board) {
        // if a piece is in the way
        if (ChessBoard.chessPiecesLocation[row][col] != null){
            if (ChessBoard.chessPiecesLocation[row][col].color == color){
                return true;
            }
            else if (ChessBoard.chessPiecesLocation[row][col].color != color){
                allowedMoves[row][col] = allowed;
                oneLegalMove = true;
                return true;
            }
        }
        else {
            //if nothing is in the way
            allowedMoves[row][col] = allowed;
            oneLegalMove = true;
        }
        return false;
    }

    public static boolean staleMate(int color) {
        oneLegalMove = false;
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                if (ChessBoard.chessPiecesLocation[r][c] == null || ChessBoard.chessPiecesLocation[r][c].color != color) {
                    continue;
                }
                ChessBoard.chessPiecesLocation[r][c].legalMoves();
                if (oneLegalMove) {
                    oneLegalMove = false;
                    return false;
                }
                if (ChessBoard.chessPiecesLocation[r][c] instanceof King king && king.color == color) {
                    if (!king.isStalemate()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    public static boolean checkBounds(int r, int c) {
        if (r >= 0 && r < boardSize && c >= 0 && c < boardSize) {
            return true;
        }
        else {
            return false;
        }
    }

    public void printCheckLocation() {
        System.out.println("The check location of the rook ");
        for (int r = 0; r < boardSize; r++) {
            System.out.println();
            for (int c = 0; c < boardSize; c++) {
                System.out.print(allowedMoves[r][c]+ " ");
            }
        }
    }
    
    public void updateKingLocation() {}
    public boolean isStalemate() {return false;}
    public int isMoveInCheck(int fromRow, int fromCol, int toRow, int toCol) {return 0;}

    @Override
    public String toString() {
        return "color " + color + ", Type " + getClass() + ", [" + row + "][" + col + "]";
    }
}