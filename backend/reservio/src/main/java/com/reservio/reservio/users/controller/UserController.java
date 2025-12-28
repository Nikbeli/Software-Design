package com.reservio.reservio.users.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.reservio.reservio.auth.dto.RegisterRequest;
import com.reservio.reservio.users.dto.UserGet;
import com.reservio.reservio.users.dto.UserUpdate;
import com.reservio.reservio.users.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;

    @PostMapping("/add")
    public ResponseEntity<UserGet> AddUser(@RequestBody RegisterRequest request) {
        UserGet user = userService.register(request);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/getAll")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserGet>> getAllUser() {
        List<UserGet> users = userService.getAllUsers();
        return users.isEmpty()
                ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                : new ResponseEntity<>(users, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserGet> updateUser(@PathVariable Long id, @RequestBody UserUpdate dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-role")
    public ResponseEntity<List<UserGet>> getUsersByRole(@RequestParam String role) {
        List<UserGet> users = userService.getUsersByRole(role);

        return users.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(users);
    }

    @GetMapping("/by_id/{id}")
    public ResponseEntity<UserGet> getUserById(@PathVariable Long id) {
        UserGet user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }
}
