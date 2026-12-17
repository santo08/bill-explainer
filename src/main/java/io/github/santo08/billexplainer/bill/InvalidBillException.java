package io.github.santo08.billexplainer.bill;

public class InvalidBillException extends RuntimeException {
    public InvalidBillException(String message) {
        super(message);
    }
}
