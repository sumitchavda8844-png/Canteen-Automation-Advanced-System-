package com.example.demo.controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Cart;
import com.example.demo.entity.MenuItem;
import com.example.demo.entity.OrderItem;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.OrderitemRepository;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
@SuppressWarnings("unused")
public class CartController {

    private final MenuItemRepository menuItemRepository;
    private final CartRepository cartrepo;
    private final OrderitemRepository orderitemrepo;
    private final UserRepository userrepo;

    public CartController(MenuItemRepository menuItemRepository, CartRepository cartrepo, UserRepository userrepo, OrderitemRepository orderitemrepo) {
        this.menuItemRepository = menuItemRepository;
        this.cartrepo = cartrepo;
        this.userrepo = userrepo;
        this.orderitemrepo = orderitemrepo;
    }

    @PostMapping("/add/{id}")
    @ResponseBody
    public ResponseEntity<String> getAddToCart(@PathVariable Long id, HttpSession session,
            RedirectAttributes redirectAttributes, Principal principal) {

        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("this item does not exist"));

        Cart cart = getCart(session, principal);

        Optional<OrderItem> existingOrder = cart.getItems()
                .stream()
                .filter(oi -> oi.getMenuItem().getId().equals(id))
                .findFirst();

        if (existingOrder.isPresent()) {
            OrderItem orderitem = existingOrder.get();
            orderitem.setQuantity(orderitem.getQuantity() + 1);
            System.out.println("Quantity increased");
        } else {
            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItem(item);
            orderItem.setQuantity(1);
            orderItem.setCart(cart);
            orderItem.setPrice((int) item.getPrice());

            cart.getItems().add(orderItem);
        }
        return ResponseEntity.ok("Item added");
    }

    @GetMapping("/All-cart")
    public String viewCart(Model model, HttpSession session) {
        Cart cart = (Cart) session.getAttribute("CART");

        if (cart == null || cart.getItems().isEmpty()) {
            cart = new Cart();
            cart.setItems(new ArrayList<>());
        }
        model.addAttribute("cartitems", cart);
        model.addAttribute("items", cart.getItems());

        return "cart";

    }

    private Cart getCart(HttpSession session, Principal principal) {
        Cart cart = (Cart) session.getAttribute("CART");

        if (cart == null) {
            cart = new Cart();
            cart.setItems(new ArrayList<>());
            attachAuthenticatedUser(cart, principal);
            session.setAttribute("CART", cart);
            System.out.println("New cart created");
        } else {
            attachAuthenticatedUser(cart, principal);
            System.out.println("Existing cart found, size = " + cart.getItems().size());
        }

        return cart;

    }

    private void attachAuthenticatedUser(Cart cart, Principal principal) {
        if (cart.getUser() == null && principal != null) {
            userrepo.findByUsername(principal.getName()).ifPresent(cart::setUser);
        }
    }

    @PostMapping("/qty") // class already has @RequestMapping("/cart")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @RequestParam Long menuItemId,
            @RequestParam int quantity,
            HttpSession session) {

        Cart cart = (Cart) session.getAttribute("CART");
        if (cart == null || cart.getItems() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cart not found"));
        }

        Optional<OrderItem> existing = cart.getItems().stream()
                .filter(i -> i.getMenuItem().getId().equals(menuItemId))
                .findFirst();

        if (existing.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Item not found in cart"));
        }

        OrderItem item = existing.get();

        if (quantity <= 0) {
            cart.getItems().remove(item); // remove item if qty is 0 or less
        } else {
            item.setQuantity(quantity);   // update existing item
        }

        int totalAmount = cart.getItems().stream()
                .mapToInt(i -> i.getPrice() * i.getQuantity())
                .sum();
        cart.setTotalAmount(totalAmount);

        session.setAttribute("CART", cart); // keep session in sync

        return ResponseEntity.ok(Map.of(
                "menuItemId", menuItemId,
                "quantity", Math.max(quantity, 0),
                "totalAmount", totalAmount
        ));
    }
}
