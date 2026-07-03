package com.example.springbootapp.service;

import com.example.springbootapp.dto.UserDto;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
public class GreetingService {

    private final AtomicLong counter = new AtomicLong();

    public String getHelloWorld() {
        return "Hello, World!";
    }

    public String getGreeting(String name) {
        return "Hello, " + name + "!";
    }

    public UserDto createUser(UserDto userDto) {
        userDto.setId(counter.incrementAndGet());
        return userDto;
    }
}
