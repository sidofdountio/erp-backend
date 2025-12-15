package com.sidof.auth.config;

import com.nimbusds.jose.jwk.RSAKey;
import com.sidof.auth.Exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.EncodedKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.UUID;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 12/2/25
 * </blockquote></pre>
 */


@Slf4j
@Component
public class KeyUtilsDraf {

    private static final String RSA = "RSA";

    @Value("spring.profiles.active")
    private String activeProfile;

    @Value("keys.private")
    private String privateKey;

    @Value("keys.public")
    private String publicKey;

    public RSAKey getRsaKeyPair() {
        return generateRSAkeyPair(privateKey, publicKey);
    }

    private RSAKey generateRSAkeyPair(String privateKeyName, String publicKeyName) {
        KeyPair keyPair;
        var keyDirectory = Paths.get("src", "main", "resources", "keys");
        verifyKeysDirectory(keyDirectory);

        if (Files.exists(keyDirectory.resolve(privateKeyName)) && Files.exists(keyDirectory.resolve(publicKeyName))) {
            log.info("Keys already exists. Loading keys form paths: {},{}", privateKeyName, publicKeyName);

            try {

                var privateKeyFile = keyDirectory.resolve(privateKeyName).toFile();
                var publicKeyFile = keyDirectory.resolve(publicKeyName).toFile();

                var keyFactory = KeyFactory.getInstance((RSA));
                byte[] publicKeyBite = Files.readAllBytes(publicKeyFile.toPath());
                EncodedKeySpec publicEncodedKeySpec = new X509EncodedKeySpec(publicKeyBite);
                RSAPublicKey rsaPublicKey = (RSAPublicKey) keyFactory.generatePublic(publicEncodedKeySpec);

                byte[] privateKeyBite = Files.readAllBytes(privateKeyFile.toPath());
                EncodedKeySpec privateEncodedKeySpec = new PKCS8EncodedKeySpec(privateKeyBite);
                RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyFactory.generatePrivate(privateEncodedKeySpec);

                var keyID = UUID.randomUUID().toString();
                log.info("Key ID {}", keyID);
                return new RSAKey.Builder(rsaPublicKey).privateKey(rsaPrivateKey).keyID(keyID).build();
            } catch (Exception e) {
                log.error(e.getMessage());
                throw new RuntimeException(e);
            }

        } else {
            if (activeProfile.equalsIgnoreCase("prod")) {
                throw new ApiException("Public and private are not available in prod env ");
            }
        }

        log.info("Generate new public and private {},{}", publicKeyName, privateKeyName);
        try {
            var keyPairGenerator = KeyPairGenerator.getInstance(RSA);
            keyPairGenerator.initialize(2048);

            keyPair = keyPairGenerator.generateKeyPair();
            RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyPair.getPrivate();
            RSAPublicKey rsaPublicKey = (RSAPublicKey) keyPair.getPublic();

            try (var fos = new FileOutputStream((keyDirectory.resolve(privateKeyName).toFile()))) {
                PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyPair.getPrivate().getEncoded());
                fos.write(keySpec.getEncoded());
            }

            try (var fos = new FileOutputStream((keyDirectory.resolve(publicKeyName).toFile()))) {
                X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyPair.getPublic().getEncoded());
                fos.write(keySpec.getEncoded());

            }
            return new RSAKey.Builder(rsaPublicKey).privateKey(rsaPrivateKey).keyID(UUID.randomUUID().toString()).build();
        } catch (Exception exception) {
            throw new ApiException(exception.getMessage());
        }


    }

    private void verifyKeysDirectory(Path keyDirectory) {
        if (!Files.exists(keyDirectory)) {
            try {
                Files.createDirectories(keyDirectory);
            } catch (Exception exception) {
                log.error(exception.getMessage());
                throw new ApiException(exception.getMessage());
            }
        }
    }


}
