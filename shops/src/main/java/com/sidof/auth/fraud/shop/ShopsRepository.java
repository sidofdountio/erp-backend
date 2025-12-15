package com.sidof.auth.fraud.shop;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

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


public interface ShopsRepository extends JpaRepository<Shop, UUID> {
}
