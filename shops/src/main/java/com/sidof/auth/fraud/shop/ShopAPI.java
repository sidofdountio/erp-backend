package com.sidof.auth.fraud.shop;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 11/26/25
 * </blockquote></pre>
 */

@RestController
@RequestMapping("api/v1/shops")
@AllArgsConstructor
public class ShopAPI {

    private final ShopsService shopsService;

    @PostMapping
    public ResponseEntity<?> addShops(@RequestBody ShopsRequest request){
        shopsService.addNewShop(request);
        return new ResponseEntity<>("shop created",HttpStatus.CREATED);
    }

}
