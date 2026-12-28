package com.shahana.banking.Exceptions;
import java.io.Serializable;
public class AccountNotFoundException extends Exception{
     private static final long serialVersionUID = 1L;

     public AccountNotFoundException(String message){
        super(message);

     }

     public AccountNotFoundException(String message, Throwable cause){
        super(message, cause);
     }
}