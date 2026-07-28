public class Pawn extends Piece{ 
    public Pawn(int row, int col, int color, PieceType type){
        super(row, col, color, type);
        System.out.println("Made a Pawn");
    }    
    
    @Override
    public int[][] legalMoves(){
        checkMoves();   
        return getLegalMoves();   
    }   

    @Override 
    protected void checkMoves() {
        final int white = 0, black = 1;
        switch (color) {
            case white -> pawnMoves(1, 2);   
            case black -> pawnMoves(-1, -2);
        }
    }
    private void pawnMoves(int oneStep, int twoSteps){
        //if the pawn hasn't moved yet it can go 2 spaces forward 
        if (hasMoved == false 
            && checkBounds((row + twoSteps), col)
            && ChessBoard.chessPiecesLocation[row + oneStep][col] == null 
            && ChessBoard.chessPiecesLocation[row + twoSteps][col] == null) {
                oneLegalMove = true;
                allowedMoves[row + twoSteps][col] = allowed;
        }
        //for moving forward one 
        if (ChessBoard.chessPiecesLocation[row + oneStep][col] == null) {
            oneLegalMove = true;
            allowedMoves[row + oneStep][col] = allowed;
        }
        
        // for attacking right  
        if (checkBounds(row + oneStep, col + oneStep) && ChessBoard.chessPiecesLocation[row + oneStep][col + oneStep] != null 
        && ChessBoard.chessPiecesLocation[row + oneStep][col + oneStep].color != color) {
            oneLegalMove = true;
            allowedMoves[row + oneStep][col + oneStep] = allowed;
        }
    
        // for attacking left
        if (checkBounds(row + oneStep, col - oneStep) && ChessBoard.chessPiecesLocation[row + oneStep][col - oneStep] != null 
        && ChessBoard.chessPiecesLocation[row + oneStep][col - oneStep].color != color) {
            oneLegalMove = true;
            allowedMoves[row + oneStep][col - oneStep] = allowed;
        }
        allowedMoves[row - oneStep][col] = invalid;
    }
}

 