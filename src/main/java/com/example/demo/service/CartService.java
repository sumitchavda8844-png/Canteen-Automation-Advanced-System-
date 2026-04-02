package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.repository.CartRepository;

@Service
public class CartService {

    @SuppressWarnings("unused")
    private final CartRepository cartrepo;

    public CartService(CartRepository cartrepo) {
        this.cartrepo = cartrepo;
    }

}
