package io.github.veliahmedov.va_auth_server.config;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.DefaultJOSEObjectTypeVerifier;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
// instead of auth server using automatically generated signing key, now we explicitly provide a persistent RSA key for better security
// JWK -> JSON Web Key (standard representation of cryptographic key used in JWT and JOSE)
// this component converts RSA public/private key pair into an RSA JWK
@Configuration
public class JwkConfig {
    //JWKSource used to obtain signing key, overall jwkSource used for providing cryptographic keys to spring sec auth server
    @Bean
    JWKSource<SecurityContext> jwkSource(
            @Value("${auth.keystore.path}") Resource jwkResourcePath,
            @Value("${auth.keystore.password}") String password,
            @Value("${auth.keystore.alias}") String alias) throws Exception {
        // security API require char[] instead of string
        char[] passwordChars = password.toCharArray();

        // PKCS12 is password-protected archive file format to store private keys, Keystore container will be used to read PKCS12  format
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        // open bytes from Resource
        try (InputStream in = jwkResourcePath.getInputStream()) {
            // read encrypted bytes from Resource and use passwordChars (original password)
            // to decrypt and verify the file hasn't been corrupted and populate keyStore with keys you extracted
            keyStore.load(in, passwordChars);
        }
        // when populated with needed keys, we retrieve private key (from configured alias) and public key (certificate associated with that entry)
        RSAPrivateKey privateKey = (RSAPrivateKey) keyStore.getKey(alias, passwordChars);
        RSAPublicKey publicKey = (RSAPublicKey) keyStore.getCertificate(alias).getPublicKey();

        // build RSA JWK, add public then private key to sign tokens, keyIDFromThumbprint calcs identifier (kid) so which public key verify which token
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyIDFromThumbprint()
                .build();

        //provide key to Spring sec (wrap RSA JWK to JWK set)
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }

    @Bean
    JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource));
        processor.setJWSTypeVerifier(new DefaultJOSEObjectTypeVerifier<>(
                new JOSEObjectType("at+jwt"), JOSEObjectType.JWT, null));
        return new NimbusJwtDecoder(processor);
    }
}
// Spring Auth server will use it to sign JWTs and expose public key through JWKS endpoint
