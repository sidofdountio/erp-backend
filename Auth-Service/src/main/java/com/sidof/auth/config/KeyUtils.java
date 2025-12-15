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
 * <br/>
 * <hr/>
 * <br/>
 * Utility class for loading or generating RSA keys for JWT signing.
 *
 * <p><b>PRODUCTION:</b>
 * Keys must already exist. If missing → the application will NOT generate them
 * and will throw an exception. This prevents accidental deployment with
 * insecure dynamically generated keys.
 *
 * <p><b>DEVELOPMENT:</b>
 * If keys do not exist, they are generated automatically inside:
 * <pre>/src/main/resources/keys</pre>
 *
 * <p>This class:
 * - Loads RSA keys from disk
 * - Generates keys only in NON-production environments
 * - Returns RSAKey compatible with Nimbus JOSE JWT
 */

@Slf4j
@Component
public class KeyUtils {

    private static final String RSA = "RSA";

    @Value("${spring.profiles.active}")
    private String activeProfile;

    /** Private key file name */
    @Value("${keys.private}")
    private String privateKeyName;

    /** Public key file name */
    @Value("${keys.public}")
    private String publicKeyName;

    /**
     * Returns the RSA key pair (public/private) for JWT signing.
     * In DEV: generates keys if missing, stored in src/main/resources/keys
     * In PROD: must exist externally; throws exception if missing
     */
    public RSAKey getRsaKeyPair() {
        return loadOrGenerateRsaKey(privateKeyName, publicKeyName);
    }

    /**
     * Load existing keys from disk or generate new keys in DEV.
     */
    private RSAKey loadOrGenerateRsaKey(String privateKeyName, String publicKeyName) {

        // Default DEV path
        Path keysDirectory = Paths.get("src", "main", "resources", "keys");
        createDirectoryIfMissing(keysDirectory);

        Path privateKeyPath = keysDirectory.resolve(privateKeyName);
        Path publicKeyPath = keysDirectory.resolve(publicKeyName);

        boolean keysExist = Files.exists(privateKeyPath) && Files.exists(publicKeyPath);

        if (keysExist) {
            log.info("RSA keys found. Loading private={} public={}", privateKeyName, publicKeyName);
            return loadExistingKeys(privateKeyPath, publicKeyPath);
        }

        // PROD environment: keys must exist
        if (activeProfile.equalsIgnoreCase("prod")) {
            throw new ApiException(
                    "RSA public/private key files are missing in PRODUCTION. " +
                            "Keys MUST be provided manually."
            );
        }

        // DEV environment: generate new keys
        log.warn("RSA keys not found. Generating new key pair (DEV environment)...");
        return generateAndSaveKeyPair(keysDirectory, privateKeyPath, publicKeyPath);
    }

    /** Load RSA keys from file paths */
    private RSAKey loadExistingKeys(Path privateKeyPath, Path publicKeyPath) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(RSA);

            // Load public key
            byte[] pubBytes = Files.readAllBytes(publicKeyPath);
            X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(pubBytes);
            RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(pubSpec);

            // Load private key
            byte[] privBytes = Files.readAllBytes(privateKeyPath);
            PKCS8EncodedKeySpec privSpec = new PKCS8EncodedKeySpec(privBytes);
            RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(privSpec);

            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(UUID.randomUUID().toString())
                    .build();

        } catch (Exception e) {
            log.error("Failed to load RSA keys: {}", e.getMessage());
            throw new ApiException("Cannot load RSA keys: " + e.getMessage());
        }
    }

    /** Generate new RSA key pair, save to disk, and return RSAKey */
    private RSAKey generateAndSaveKeyPair(Path directory, Path privateKeyPath, Path publicKeyPath) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(RSA);
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();

            RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
            RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

            // Save private key
            try (var fos = new FileOutputStream(privateKeyPath.toFile())) {
                fos.write(new PKCS8EncodedKeySpec(privateKey.getEncoded()).getEncoded());
            }

            // Save public key
            try (var fos = new FileOutputStream(publicKeyPath.toFile())) {
                fos.write(new X509EncodedKeySpec(publicKey.getEncoded()).getEncoded());
            }

            log.info("Generated new RSA key pair: private={}, public={}", privateKeyPath, publicKeyPath);

            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(UUID.randomUUID().toString())
                    .build();

        } catch (Exception e) {
            throw new ApiException("Failed to generate RSA keys: " + e.getMessage());
        }
    }

    /** Ensure directory exists */
    private void createDirectoryIfMissing(Path directory) {
        try {
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
                log.info("Created RSA keys directory: {}", directory.toAbsolutePath());
            }
        } catch (Exception e) {
            throw new ApiException("Failed to create keys directory: " + e.getMessage());
        }
    }
}
