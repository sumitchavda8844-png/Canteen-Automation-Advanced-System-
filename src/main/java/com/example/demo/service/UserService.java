package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.exception.UsernameNotFoundException;
import com.example.demo.repository.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userrepo;

    public List<User> getAllUserList() {
        return userrepo.findAll();
    }

    public void deleteUser(Long userId) {
        if (userrepo.findById(userId).isPresent()) {
            userrepo.deleteById(userId);

        } else {
            throw new UsernameNotFoundException("This User Does Not Exist In Database");
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws org.springframework.security.core.userdetails.UsernameNotFoundException {
        Optional<User> user = userrepo.findByUsername(username);
        if (user.isPresent()) {
            var userObj = user.get();
            return org.springframework.security.core.userdetails.User.builder()
                    .username(userObj.getUsername())
                    .password(userObj.getPassword())
                    .roles(userObj.getRole())
                    .build();
        }
        throw new UnsupportedOperationException("Unimplemented method 'loadUserByUsername'");
    }

}
