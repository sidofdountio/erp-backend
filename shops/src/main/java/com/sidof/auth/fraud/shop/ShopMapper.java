package com.sidof.auth.fraud.shop;

import org.springframework.stereotype.Service;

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


@Service
public class ShopMapper {

    public Shop toShop(ShopsRequest request){
        return Shop.builder()
                .name(request.name())
                .code(request.code())
                .build();
    }
}
