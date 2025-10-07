package com.example.MyTodoApp.Service;

import com.example.MyTodoApp.Repository.userRepository;
import com.example.MyTodoApp.models.user;
import org.springframework.beans.factory.annotation.Autowired;

public class userService {
    @Autowired
    private userRepository userRepository;

    public user createUser(user user){
        return userRepository.save(user);
    }

    public user getUserbyID(Long id){
        return userRepository.findById(id).orElseThrow(()->new RuntimeException("not found"));
    }
}
