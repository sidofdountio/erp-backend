package com.sidof.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 12/12/25
 * </blockquote></pre>
 */

@RestController
@RequestMapping("/resource")
public class ResourceController {

    @GetMapping("/read")
    public ResponseEntity<String> read(Authentication authentication){
        return new ResponseEntity<>("HELLO READ "+ authentication.getAuthorities(),HttpStatus.OK);
    }

    @PostMapping("/write")
    public ResponseEntity<String> write(Authentication authentication){
        return new ResponseEntity<>("HELLO WRITE",HttpStatus.OK);
    }
}
