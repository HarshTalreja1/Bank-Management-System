package exceptions;

public class InSufficientFundsException extends RuntimeException{
    public InSufficientFundsException(String message) {
        super(message);
    }
}
