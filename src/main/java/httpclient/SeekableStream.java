package httpclient;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/** An in-memory stream that can report and change its read position. */
public class SeekableStream extends ByteArrayInputStream {
    public SeekableStream(String s) {
        super(s.getBytes(StandardCharsets.UTF_8));
    }

    public long tell() {
        return pos;
    }

    public void seek(long position) {
        pos = (int) position;
    }
}
