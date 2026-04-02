package com.example.demo.exception;

@SuppressWarnings("unused")
public class CategoryNotfoundException extends RuntimeException {

    private String massege;

    public CategoryNotfoundException() {
    }

    public CategoryNotfoundException(String msg) {
        super(msg);
        this.massege = msg;
    }

}
