package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;

@Controller
@SuppressWarnings("unused")
public class UserController {

    private final UserService userService;
    private final UserRepository userrepo;

    public UserController(UserService userService, UserRepository userrepo) {
        this.userService = userService;
        this.userrepo = userrepo;
    }

    @GetMapping("/allusers")
    public List<User> getMappinAllUsers() {
        return userService.getAllUserList();
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String getRegister() {
        return "register";
    }

    /**
     * @PostMapping("/register")
     *
     *      *public String register(@RequestBody User user) { userrepo.save(user);
     * return "success"; }*
     */
    @DeleteMapping("/user/remove/{Userid}")
    public ResponseEntity<String> userRemove(@PathVariable Long Userid) {
        userService.deleteUser(Userid);
        return ResponseEntity.ok("Successfully deleted user");
    }

}
