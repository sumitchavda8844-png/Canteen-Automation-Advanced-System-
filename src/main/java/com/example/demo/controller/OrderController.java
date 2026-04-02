package com.example.demo.controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.entity.Cart;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.User;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.OrderitemRepository;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Order")
@SuppressWarnings("unused")
public class OrderController {

    private final MenuItemRepository menurepo;
    private final OrderitemRepository orderrepo;
    private final UserRepository userrepo;

    public OrderController(MenuItemRepository menurepo, OrderitemRepository orderrepo, UserRepository userrepo) {
        this.menurepo = menurepo;
        this.orderrepo = orderrepo;
        this.userrepo = userrepo;
    }

    @GetMapping("/get-AllOrders")
    public String getAllOrders(Model model, HttpSession session, Principal principal) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            cart = new Cart();
            cart.setItems(new ArrayList<>());

        }
        String userName = "Guest";
        String email = "Guest Email";
        String number = "0000000000";
        String address = "No Address";

        if (cart.getUser() != null) {
            userName = cart.getUser().getUsername();
            email = cart.getUser().getEmail();
            number = Long.toString(cart.getUser().getPhoneNumber());
            address = cart.getUser().getAddress();
        }

        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        model.addAttribute("totalAmount", total);
        model.addAttribute("cartitems", cart);
        model.addAttribute("items", cart.getItems());
        model.addAttribute("userName", userName);
        model.addAttribute("email", email);
        model.addAttribute("number", number);
        model.addAttribute("address", address);
        return "order";
    }

    @PostMapping("/plusqty/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> postMethodName(@PathVariable Long id, HttpSession session) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "cart not found");
            return ResponseEntity.badRequest().body(error);
        }

        Optional<OrderItem> existingOrder = cart.getItems()
                .stream()
                .filter(io -> io.getMenuItem().getId().equals(id))
                .findFirst();

        if (existingOrder.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        OrderItem orderItem = existingOrder.get();
        orderItem.setQuantity(orderItem.getQuantity() + 1);

        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        Map<String, Object> response = new HashMap<>();
        response.put("menuItemId", id);
        response.put("quantity", orderItem.getQuantity());
        response.put("totalAmount", total);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/minusqty/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> minusQuentity(@PathVariable Long id, HttpSession session) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "cart not found");
            return ResponseEntity.badRequest().body(error);
        }

        Optional<OrderItem> existingItem = cart.getItems()
                .stream()
                .filter(io -> io.getMenuItem().getId().equals(id))
                .findFirst();

        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        OrderItem orderitem = existingItem.get();

        if (orderitem.getQuantity() > 0) {
            orderitem.setQuantity(orderitem.getQuantity() - 1);
        }

        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getQuantity() * item.getPrice())
                .sum();

        Map<String, Object> response = new HashMap<>();
        response.put("menuItemId", id);
        response.put("totalAmount", total);
        response.put("quantity", orderitem.getQuantity());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deleteitem/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(HttpSession session, @PathVariable Long id) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Alredy Deleted"));
        }

        Optional<OrderItem> existingOrder = cart.getItems()
                .stream()
                .filter(io -> io.getMenuItem().getId().equals(id))
                .findFirst();
        if (!existingOrder.isEmpty()) {
            cart.setItems(null);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("menuItemId", id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/accept")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> acceptOrder(HttpSession session, Principal principal) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cart is empty"));
        }

        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Please log in to place an order"));
        }
        userrepo.findByUsername(principal.getName()).ifPresent(cart::setUser);
        cart.getItems().forEach(item -> item.setCart(cart));
        int totalAmount = cart.getItems().stream()
                .mapToInt(item -> item.getPrice() * item.getQuantity())
                .sum();
        cart.setTotalAmount(totalAmount);

        List<OrderItem> savedItems = orderrepo.saveAll(cart.getItems());

        session.removeAttribute("CART");

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Order accepted successfully");
        if (!savedItems.isEmpty()) {
            response.put("orderItemId", savedItems.get(0).getOrderItemId());
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recipt/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRecipt(@PathVariable("id") Long orderItemId) {
        Optional<OrderItem> orderOpt = orderrepo.findById(orderItemId);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        OrderItem order = orderOpt.get();

        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getOrderItemId());
        data.put("quantity", order.getQuantity());
        data.put("price", order.getPrice());
        data.put("lineTotal", order.getPrice() * order.getQuantity());

        if (order.getMenuItem() != null) {
            data.put("menuItemId", order.getMenuItem().getId());
            data.put("menuItemName", order.getMenuItem().getName());
        }

        if (order.getCart() != null) {
            data.put("cartId", order.getCart().getCartId());
            data.put("total", order.getCart().getTotalAmount());
            if (order.getCart().getUser() != null) {
                data.put("userName", order.getCart().getUser().getUsername());
                data.put("email", order.getCart().getUser().getEmail());
                data.put("phone", order.getCart().getUser().getPhoneNumber());
            }
        }

        return ResponseEntity.ok(data);
    }

    @PostMapping("/bill")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> something(HttpSession session, Principal principal) {
        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cart is empty"));
        }
        userrepo.findByUsername(principal.getName()).ifPresent(cart::setUser);
        User user = new User();
        Map<String, Object> data = new HashMap<>();
        data.put("userName", principal.getName());
        data.put("email", user.getEmail());
        data.put("phoneNumber", user.getPhoneNumber());
        data.put("address", user.getAddress());
        return ResponseEntity.ok(data);
    }

    @PostMapping("/remove")
    public ResponseEntity<String> removeCart(@PathVariable("id") Long orderItemId) {

        return ResponseEntity.ok("successfully");
    }

}
