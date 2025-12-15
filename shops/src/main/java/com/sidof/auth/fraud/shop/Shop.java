package com.sidof.auth.fraud.shop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 11/25/25
 * </blockquote></pre>
 */

@Table(name = "shop")

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Shop {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;
    private String code;

//    private String email;
//    private String managerMame;
//    @Column(name = "contact_phone")
//    private String contactPhone;

//    @NotNull
//    @Enumerated(EnumType.STRING)
//    private ShopCategory category;
}
