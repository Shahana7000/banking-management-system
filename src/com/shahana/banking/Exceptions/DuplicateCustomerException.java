package com.shahana.banking.Exceptions;
import java.io.Serializable;
public class DuplicateCustomerException extends Exception{
    private static final long serialVersionUID = 1L;
    public DuplicateCustomerException(String message){
        super(message);
    }
    public DuplicateCustomerException(String message, Throwable cause ){
        super(message, cause);
    }
}