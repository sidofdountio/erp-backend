package com.sidof.auth.request;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1
 * Licence   : All Right Reserved BIS
 * Since    : 12/8/25
 * </blockquote></pre>
 */

public record RegistrationResponse(
        String userUuid,
        String email,
        String message
) {}

