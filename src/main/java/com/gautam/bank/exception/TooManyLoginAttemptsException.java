package com.gautam.bank.exception;

public class TooManyLoginAttemptsException extends RuntimeException {

    public TooManyLoginAttemptsException() {
        super("Too many failed logins. Please wait a minute and try again");
    }
}
