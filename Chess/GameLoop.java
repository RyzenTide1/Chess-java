public class GameLoop {
    public static boolean win = false;
    private final int invalid = -1;
    static final int whiteTurn = 0;
    static final int blackTurn = 1;
    MovePiece movePiece = new MovePiece();
    public static int playerTurn = 0;
        // 0 for white pieces 
        // 1 for black pieces

    public GameLoop(){
        ChessBoard.makeObject();
    }

    public MoveStatus gameUpdate(int fromRow, int fromCol, int toRow, int toCol) {
        final int check = 1, checkMate = 2;
        Piece[][] location = ChessBoard.getChessBoardObject();
        int status = isCheckMate();
        if (status == checkMate) {
            return MoveStatus.CheckMate;
        }
        if (location[fromRow][fromCol] instanceof King king) {
            status = king.isMoveInCheck(fromRow, fromCol, toRow, toCol);
            MoveStatus status2 = MoveStatus.Safe;
            switch (status) {
                case checkMate -> status2 = MoveStatus.CheckMate;
                case check -> status2 = MoveStatus.invalid;
            }
            if (status2 == MoveStatus.invalid) {
                return MoveStatus.invalid;
            }
            else if (status2 == MoveStatus.CheckMate) {
                return MoveStatus.CheckMate;
            }
        }
        if (Piece.staleMate(playerTurn)) {
            return MoveStatus.Draw;
        }
        if (movePiece.updateBoard(fromRow, fromCol, toRow, toCol, playerTurn) != invalid) {
            playerTurn++;
            playerTurn %= 2;
            return MoveStatus.Safe;
        }
        return MoveStatus.invalid;
    }

    private int isCheckMate() {
        int row = -1, col = -1;
        switch (playerTurn) {
            case whiteTurn -> {
                row = Piece.whiteKingRow;
                col = Piece.whiteKingCol;
            }
            case blackTurn -> {
                row = Piece.blackKingRow;
                col = Piece.blackKingCol;
            }
        }
        return ChessBoard.chessPiecesLocation[row][col].isMoveInCheck(row,col,row,col);
    }
}
