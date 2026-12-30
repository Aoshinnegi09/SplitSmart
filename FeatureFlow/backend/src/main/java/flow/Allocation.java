package flow;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class Allocation {
    private Allocation() {}

    public static int bucket(String project, String environment, String flag, String salt, String subject) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            for (String field : new String[]{project, environment, flag, salt, subject}) {
                if (field == null || field.isBlank()) {
                    throw new IllegalArgumentException("Missing allocation field");
                }
                byte[] bytes = field.getBytes(StandardCharsets.UTF_8);
                digest.update(ByteBuffer.allocate(4).putInt(bytes.length).array());
                digest.update(bytes);
            }
            return Integer.remainderUnsigned(ByteBuffer.wrap(digest.digest()).getInt(), 10_000);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
