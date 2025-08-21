package com.sajjad.LogAPI;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import java.lang.reflect.Method;
import java.util.HashMap;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@Valid @RequestBody UserCreateRequest req) {
        var saved = service.create(req.getName(), req.getAddress());
        log.info("Create request valid. name='{}', address='{}'", req.getName(), req.getAddress());
        Map<String, Object> resp = new HashMap<>();
        resp.put("status", "success");
        resp.put("id", saved.getId());
        resp.put("name", saved.getName());
        resp.put("address", saved.getAddress());
        return resp;
    }

    @GetMapping
    public java.util.List<User> all() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Map<String, Object> one(@PathVariable Long id) {
        var u = service.getById(id);
        if (u == null) {
            log.error("User not found id={}", id);
            throw new RuntimeException("User with id=" + id + " not found");
        }
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("name", u.getName());
        m.put("address", u.getAddress());
        m.put("createdAt", u.getCreatedAt());
        log.info("User with id={} found: {}", id, m);
        return m;

    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
        log.error("Create request invalid. errors={}", fieldErrors);
        Map<String, Object> resp = new HashMap<>();
        resp.put("status", "error");
        resp.put("errors", fieldErrors);
        return resp;
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleRuntime(RuntimeException ex) {
        log.error("Error: {}", ex.getMessage());
        Map<String, Object> resp = new HashMap<>();
        resp.put("status", "error");
        resp.put("message", ex.getMessage());
        return resp;
    }

}
