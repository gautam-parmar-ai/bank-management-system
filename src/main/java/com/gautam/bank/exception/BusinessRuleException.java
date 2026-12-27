package com.gautam.bank.exception;

public class BusinessRuleException  extends  RuntimeException {
    
    public BusinessRuleException(String message){
        super(message);
    }
}
