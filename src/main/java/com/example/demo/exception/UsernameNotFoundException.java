package com.example.demo.exception;

@SuppressWarnings("unused")
public class UsernameNotFoundException extends RuntimeException {

    private String massege;

    public UsernameNotFoundException() {
    }

    public UsernameNotFoundException(String msg) {
        super(msg);
        this.massege = msg;

    }
}
