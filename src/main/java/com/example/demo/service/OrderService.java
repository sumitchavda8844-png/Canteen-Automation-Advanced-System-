package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Cart;
import com.example.demo.repository.CartRepository;

@Service
public class OrderService {

    private final CartRepository cartrepo;

    public OrderService(CartRepository cartrepo) {
        this.cartrepo = cartrepo;

    }

    public List<Cart> getAllOrderItemOfUser(Long userId) {
        return cartrepo.findByUserUserId(userId);
    }
}
