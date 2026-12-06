package fr.telecare.interventions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
class Idempotency {
    final ReceiptRepository receipts;
    final ObjectMapper json;
    Idempotency(ReceiptRepository receipts, ObjectMapper json) {
        this.receipts = receipts;
        this.json = json;
    }

    // Called inside the same local transaction as the business insert.
    long once(String key, Object input, Supplier<Long> insert) {
        if (key == null || key.isBlank() || key.length() > 100) throw Errors.invalid("Clé obligatoire, 100 caractères maximum");
        String fingerprint;
        try {
            fingerprint = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(json.writeValueAsBytes(input)));
        } catch (Exception e) { throw new IllegalStateException(e); }
        var known = receipts.findById(key);
        if (known.isPresent()) {
            if (!known.get().fingerprint.equals(fingerprint)) throw Errors.conflict("Clé déjà utilisée avec un autre contenu");
            return known.get().resourceId;
        }
        Receipt r = new Receipt();
        r.requestKey = key;
        r.fingerprint = fingerprint;
        r.resourceId = insert.get();
        receipts.save(r);
        return r.resourceId;
    }
}
