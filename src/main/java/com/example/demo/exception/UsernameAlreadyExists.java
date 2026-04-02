package com.example.demo.exception;

@SuppressWarnings("unused")
public class UsernameAlreadyExists extends RuntimeException {

    private String massege;

    public UsernameAlreadyExists() {
    }

    public UsernameAlreadyExists(String msg) {
        super(msg);
        this.massege = msg;

    }
}
