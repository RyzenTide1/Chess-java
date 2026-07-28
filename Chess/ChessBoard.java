public class ChessBoard {
    public static final int everyRow = 8;
    public static final int everyCol = 8;
    static public final int boardSize = 8;
    private static final int boardSizeIndex = 7;
    public static Piece[][] chessPiecesLocation = new Piece[everyRow][everyCol];
    private static String chessBoard[][] = {
        {"r","n","b","q","k","b","n","r"},
        {"p","p","p","p","p","p","p","p"},
        {" "," "," "," "," "," "," "," "},
        {" "," "," "," "," "," "," "," "},
        {" "," "," "," "," "," "," "," "},
        {" "," "," "," "," "," "," "," "},
        {"P","P","P","P","P","P","P","P"},
        {"R","N","B","Q","K","B","N","R"}};
    
    public static String[][] getChessBoard() {
        String[][] copy = new String[everyRow][everyCol];
        for (int i = 0; i < boardSize; i++){
            copy[i] = chessBoard[i].clone();
        }
        
        return copy;
    }

    public static Piece[][] getChessBoardObject() {
        Piece[][] copy = new Piece[everyRow][everyCol];
        for (int i = 0; i < boardSize; i++){ 
            copy[i] = chessPiecesLocation[i].clone();
        } 
        return copy;
    }

    public static void setChessPieceLocation(Piece pieceType, int toRow, int toCol, int fromRow, int fromCol, String pieceBeingMoved){
        chessPiecesLocation[toRow][toCol] = pieceType;
        chessPiecesLocation[fromRow][fromCol] = null;
        chessPiecesLocation[toRow][toCol].hasMoved = true;
        chessBoard[fromRow][fromCol] = " ";
        chessBoard[toRow][toCol] = pieceBeingMoved;
        pieceType.row = toRow;
        pieceType.col = toCol;
    }

    //castling
    public static void setChessPieceLocation(Piece king, Piece rook, int col_Inbetween,int fromRow, int fromCol, int toRow, int toCol) {
        final int left = 1, right = 6;
        int rookLocation = -1;
        if (col_Inbetween == left) {
            rookLocation = col_Inbetween +2;
            col_Inbetween++;
        }
        else if (col_Inbetween == right) {
            rookLocation = col_Inbetween -1;
        }
        chessPiecesLocation[fromRow][col_Inbetween] = king;
        chessBoard[fromRow][col_Inbetween] = chessBoard[fromRow][fromCol];
        
        chessPiecesLocation[fromRow][fromCol] = null;
        chessBoard[fromRow][fromCol] = " ";

        chessPiecesLocation[toRow][rookLocation] = rook;
        chessBoard[toRow][rookLocation] = chessBoard[toRow][toCol];

        chessPiecesLocation[toRow][toCol] = null;
        chessBoard[toRow][toCol] = " ";
        king.row = toRow;
        king.col = col_Inbetween;
        king.hasMoved = true;
        rook.row = toRow;
        rook.col = rookLocation;
        rook.hasMoved = true;
        king.updateKingLocation();
    }    
    public static void printBoard(){
        int count = 8;
        System.out.println("  ~~~~~~~~~~~~~~~~~");
        for (int row = boardSizeIndex; row >= 0; row--){
            System.out.print(count + " |");
            for (int col = 0; col < everyCol; col++){
                System.out.print(chessBoard[row][col] + "|");
            }
            //System.out.print("|");
            System.out.println();
            count--;
        }
        System.out.println("  ~~~~~~~~~~~~~~~~~");
        System.out.println("   a b c d e f g h");
        //System.out.println("the value of (0,0) is " + chessBoard[0][0]);
        
        
    }
    public static void makeObject(){
    final int whitePiece = 0;
    final int blackPiece = 1;
        int color = whitePiece;
        for (int row = 0; row < everyRow; row++){
            for (int col = 0; col < everyCol; col++){
                if (chessBoard[row][col].equals(" ")) {
                    chessPiecesLocation[row][col] = null;
                }
                if (Character.isUpperCase(chessBoard[row][col].charAt(0))) {
                    color = blackPiece;
                }
                else if (Character.isLowerCase(chessBoard[row][col].charAt(0))) {
                    color = whitePiece;
                }
                String piece = chessBoard[row][col].toLowerCase();
                switch (piece) {
                    case "r" -> chessPiecesLocation[row][col] = new Rook(row, col, color, PieceType.Rook);
                    case "b" -> chessPiecesLocation[row][col] = new Bishop(row, col, color, PieceType.Bishop);
                    case "q" -> chessPiecesLocation[row][col] = new Queen(row, col, color, PieceType.Queen);
                    case "n" -> chessPiecesLocation[row][col] = new Knight(row, col, color, PieceType.Knight);
                    case "p" -> chessPiecesLocation[row][col] = new Pawn(row, col, color, PieceType.Pawn);
                    case "k" -> chessPiecesLocation[row][col] = new King(row, col, color, PieceType.King);        
                }
            }
        }
    }
    public static void resetGame() {
        String[][] startGame = {
            {"r","n","b","q","k","b","n","r"},
            {"p","p","p","p","p","p","p","p"},
            {" "," "," "," "," "," "," "," "},
            {" "," "," "," "," "," "," "," "},
            {" "," "," "," "," "," "," "," "},
            {" "," "," "," "," "," "," "," "},
            {"P","P","P","P","P","P","P","P"},
            {"R","N","B","Q","K","B","N","R"}};
        chessBoard = startGame;
        makeObject();
    }
}