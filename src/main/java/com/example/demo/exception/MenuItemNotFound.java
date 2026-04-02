package com.example.demo.exception;

@SuppressWarnings("unused")
public class MenuItemNotFound extends RuntimeException {

    private String massege;

    public MenuItemNotFound() {
    }

    public MenuItemNotFound(String msg) {
        super(msg);
        this.massege = msg;
    }

}
