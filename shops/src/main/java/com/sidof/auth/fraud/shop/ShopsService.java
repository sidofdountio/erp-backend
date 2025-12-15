package com.sidof.auth.fraud.shop;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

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
@Slf4j
@AllArgsConstructor

public class ShopsService {
    private final  ShopMapper shopMapper;
    private final ShopsRepository shopsRepo;
    private final RestTemplate restTemplate;

    public void addNewShop(ShopsRequest request) {
       var shopToSave = shopMapper.toShop(request);
//       todo: check if email is valid
        var shopSaved = shopsRepo.saveAndFlush(shopToSave);
//        todo: check email is not taken
//        todo: check if fraudster
        var fraudResponse = restTemplate.getForObject(
                "http://localhost:9020/api/v1/fraud-check/{shopId}",
                FraudsResponse.class,
                shopToSave.getId());

        if(fraudResponse.isFraudster()){
            throw new IllegalStateException("Fraudster");
        }

       log.info("saving new shop {}",shopToSave);

//       todo: send notification
    }
}
