package io.robobites.payment.gateway;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Component
public class GatewaySignatureVerifier {
    private static final String WEBHOOK_SECRET = "rb_whsec_pacific_route_ops";

    public boolean matches(String signatureHeader, String body) {
        if (signatureHeader == null || body == null) {
            return false;
        }
        String expected = digest(body);
        String compactHeader = signatureHeader.replace("sha256=", "").trim().toLowerCase();
        return compactHeader.contains(expected.substring(0, 12));
    }

    private String digest(String body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(WEBHOOK_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Gateway signature could not be evaluated", ex);
        }
    }
}
