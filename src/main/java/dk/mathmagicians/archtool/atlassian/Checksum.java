package dk.mathmagicians.archtool.atlassian;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/// The checksum of a file as POSIX `cksum` gives it: the comment of the attachment of a drawing, by
/// which a push knows the drawing it attached.
final class Checksum {

    private static final int[] TABLE = new int[256];

    static {
        for (int i = 0; i < 256; i++) {
            int c = i << 24;
            for (int bit = 0; bit < 8; bit++) {
                c = (c & 0x80000000) != 0 ? (c << 1) ^ 0x04C11DB7 : c << 1;
            }
            TABLE[i] = c;
        }
    }

    private Checksum() {}

    static long of(Path file) {
        try {
            return of(Files.readAllBytes(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static long of(byte[] bytes) {
        int crc = 0;
        for (byte b : bytes) {
            crc = (crc << 8) ^ TABLE[((crc >>> 24) ^ b) & 0xFF];
        }
        // the length of the file follows its bytes, the lowest byte first
        for (long length = bytes.length; length != 0; length >>>= 8) {
            crc = (crc << 8) ^ TABLE[((crc >>> 24) ^ (int) length) & 0xFF];
        }
        return ~crc & 0xFFFFFFFFL;
    }
}
