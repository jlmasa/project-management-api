package com.jlmasa.pms_backend.integration.service;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class WebhookSignatureVerifier {

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    public boolean isValid(String payload, String providedSignatureHex, String sharedSecret){
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(sharedSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] computed = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            byte[] provided = hexToBytes(providedSignatureHex);
            return MessageDigest.isEqual(computed, provided);
        }catch (Exception ex){
            return false;
        }
    }

    private static byte[] hexToBytes(String hex){
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i =0; i <len; i +=2){
            data[i/2] = (byte) ((Character.digit(hex.charAt(i), 16) <<4) + Character.digit(hex.charAt(i+1), 16));
        }
        return data;
    }
}
