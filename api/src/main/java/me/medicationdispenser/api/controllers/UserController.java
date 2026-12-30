package me.medicationdispenser.api.controllers;

import java.util.List;
import me.medicationdispenser.api.models.User;
import me.medicationdispenser.api.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {

        return userRepository.findAll();

    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {

        return userRepository.findById(id)
                             .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                            "no user found with id " + id));

    }

    @PostMapping("/users")
    public User postUser(@RequestBody User user) {

        return userRepository.save(user);

    }

    @PutMapping("/users/{id}")
    public User putUser(@PathVariable Long id, @RequestBody User user) {

        userRepository.findById(id)
                      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                     "no user found with id " + id));

        user.setId(id);
        userRepository.save(user);

        return user;

    }

    @DeleteMapping("/users/{id}")
    public User deleteUser(@PathVariable Long id) {

        User user = userRepository.findById(id)
                                  .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                                 "no user found with id " + id));

        userRepository.delete(user);

        return user;

    }
}
