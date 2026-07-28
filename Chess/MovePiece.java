public class MovePiece {
    private String[][] board;
    private Piece[][] pieceLoaction;
    static final int invalid = -1;
    static final int validMove = 0;
    static final int fromLetter = 0;
    static final int toLetter = 2;
    static final int fromNum = 1;
    static final int toNum = 3;
    static final int whiteTurn = 0;
    static final int blackTurn = 1;
    private final int check = 1;

    // private int[] getLocation(){
    //     try { // remove or fix the catch statement
    //         char[] splitMove = move.toCharArray();
    //         int[] coordinateForMove = new int[4];
    //         String[] convertLetters = {"a","b","c","d","e","f","g","h"};

    //         coordinateForMove[1] = Integer.parseInt(splitMove[1] + "") - 1;
    //         coordinateForMove[3] = Integer.parseInt(splitMove[3] + "") - 1;
    //         for (int i = 0; i < convertLetters.length; i++){
    //             if (convertLetters[i].equals(splitMove[0] + "")){
    //                 coordinateForMove[fromLetter] = i;
    //             }
    //             if (convertLetters[i].equals(splitMove[2] + "")){
    //                 coordinateForMove[toLetter] = i;
    //             }
    //         }
            
    //         //catches moving the piece to the same square
    //         if (coordinateForMove[fromLetter] == coordinateForMove[toLetter] && coordinateForMove[fromNum] == coordinateForMove[toNum]){
    //             System.out.println("They are the same ");
    //             return null;
    //         }
    //         return coordinateForMove;
    //     }
    //     catch (Exception e){
    //         return null;
    //     } 
    // }    
    private boolean pawnPromotion(int fromRow, int fromCol, int toRow, int toCol, int playerTurn) {
        final int boardTop = 7, boardBottem = 0;
        if (toRow == boardTop || toRow == boardBottem ) {
            if (playerTurn == whiteTurn) {
                if (ChessBoard.chessPiecesLocation[fromRow][fromCol] instanceof Pawn && ChessBoard.chessPiecesLocation[boardTop][toCol] == null) {
                    System.out.println("Promoting White pawn");
                    ChessBoard.setChessPieceLocation(new Queen(boardTop, toCol, whiteTurn, PieceType.Queen), toRow, toCol, fromRow, fromCol, "q");
                    return true;
                }
            }
            else if (playerTurn == blackTurn) {
                if (ChessBoard.chessPiecesLocation[fromRow][fromCol] instanceof Pawn && ChessBoard.chessPiecesLocation[boardBottem][toCol] == null) {
                    System.out.println("Promoting Black pawn");
                    ChessBoard.setChessPieceLocation(new Queen(boardBottem, toCol, blackTurn, PieceType.Queen), toRow, toCol, fromRow, fromCol, "Q");
                    return true;
                }
            }
        }
        return false;
    }
    
    public int updateBoard(int fromRow, int fromCol, int toRow, int toCol, int playerTurn){
        this.board = ChessBoard.getChessBoard();
        this.pieceLoaction = ChessBoard.getChessBoardObject();
        String pieceBeingMoved = board[fromRow][fromCol];
        
        //castling
        if (castling(fromRow, fromCol, toRow, toCol, playerTurn)) {return validMove;}

        //illegal move
        if (cancelIllegalMove(fromRow, toRow, fromCol, toCol, playerTurn) == invalid) {return invalid;}

        //pawn promotion
        if (pawnPromotion(fromRow, fromCol, toRow, toCol, playerTurn)) {return validMove;}
        
        //moves the piece
        //ChessBoard.chessPiecesLocation[fromRow][fromCol].printAllowedMoves();
        ChessBoard.setChessPieceLocation(pieceLoaction[fromRow][fromCol], toRow, toCol, fromRow, fromCol, pieceBeingMoved); 
        if (ChessBoard.chessPiecesLocation[toRow][toCol] instanceof King) {ChessBoard.chessPiecesLocation[toRow][toCol].updateKingLocation();}             
        return validMove;
    } 

    private boolean castling(int fromRow, int fromCol, int toRow, int toCol, int playerTurn) {
        final int kingMoves = 2;
        final int left = 0, right = 1;
        if (!Piece.checkBounds(fromRow, fromCol) || !Piece.checkBounds(toRow, toCol)) {
            return false;
        }
        int col_Inbetween;
        if (ChessBoard.chessPiecesLocation[fromRow][fromCol] instanceof King king
            && !(ChessBoard.chessPiecesLocation[fromRow][fromCol].hasMoved) 
            && ChessBoard.chessPiecesLocation[toRow][toCol] instanceof Rook rook
            && !(ChessBoard.chessPiecesLocation[toRow][toCol].hasMoved)
            && ChessBoard.chessPiecesLocation[fromRow][fromCol].color == ChessBoard.chessPiecesLocation[toRow][toCol].color) {
                //Piece king = ChessBoard.chessPiecesLocation[fromRow][fromCol], rook = ChessBoard.chessPiecesLocation[toRow][toCol];
                
                //right side castle
                if (fromCol < toCol) {
                    for (col_Inbetween = fromCol +1; col_Inbetween <= fromCol + kingMoves; col_Inbetween++){
                        if (ChessBoard.chessPiecesLocation[toRow][col_Inbetween] != null) {
                            return false;
                        }
                        if (!king.noCastlingInCheck(right, king)) {return false;}
                    }
                    ChessBoard.setChessPieceLocation(king, rook, col_Inbetween -1, fromRow, fromCol, toRow, toCol);
                    return true;
                }
                //left side castle
                else if (fromCol > toCol) {
                    for (col_Inbetween = fromCol -1; col_Inbetween >= fromCol - kingMoves; col_Inbetween--){
                        if (ChessBoard.chessPiecesLocation[toRow][col_Inbetween] != null) {
                            return false;
                        }
                        if (!king.noCastlingInCheck(left, king)) {return false;}
                    }
                    ChessBoard.setChessPieceLocation(king, rook, col_Inbetween, fromRow, fromCol, toRow, toCol);
                    return true;
                }
            } 
        return false;
    }

    private int cancelIllegalMove(int fromRow, int toRow, int fromCol, int toCol, int playerTurn) {
        //stops the move if piece isn't the players turn
        if (playerTurn == whiteTurn){
            if (!board[fromRow][fromCol].equals(board[fromRow][fromCol].toLowerCase())){ // only allows white to move white pieces by checking if it's upper case
                System.out.println("It is not blacks turn");
                return invalid;
            }
        }
        else if (playerTurn == blackTurn){
            if (!board[fromRow][fromCol].equals(board[fromRow][fromCol].toUpperCase())){
                System.out.println("It is not whites turn");
                return invalid;
            }
        }

        //stops the move if the player is trying to move a non existant piece or the piece cannot reach the location its trying to be moved from
        if (board[fromRow][fromCol].equals(" ")){
            return invalid;
        }
        if (legalCheck(fromRow, fromCol, toRow, toCol) == invalid) {
            return invalid;
        }

        //stops the player from moving when in check
        if (playerTurn == whiteTurn) {
            if (ChessBoard.chessPiecesLocation[Piece.whiteKingRow][Piece.whiteKingCol] instanceof King king) {
                if (king.isMoveInCheck(fromRow, fromCol, toRow, toCol) == check) {
                    System.out.println("White king is in check");
                    return invalid;
                }
            }
        }
        else if (playerTurn == blackTurn) {
            if (ChessBoard.chessPiecesLocation[Piece.blackKingRow][Piece.blackKingCol] instanceof King king) {
                if (king.isMoveInCheck(fromRow, fromCol, toRow, toCol) == check) {
                    System.out.println("Black king is in check");
                    return invalid;
                }
            }
        }
        return validMove;
    }

    private int legalCheck(int fromRow, int fromCol, int toRow, int toCol){
        //gets the legal moves for the piece you are trying to move
        Piece[][] chessPiecesLocation = ChessBoard.getChessBoardObject();
        final int allowedMove = 1;
        final int notAllowed = -1;
        
        int[][] legalMoves = chessPiecesLocation[fromRow][fromCol].legalMoves();
        if (legalMoves[toRow][toCol] == allowedMove){
            return allowedMove;
        }
        return notAllowed;
    }

}
