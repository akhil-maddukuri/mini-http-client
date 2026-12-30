package httpclient;

import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Redirects /start to /end, and waits for as many bytes as Content-Length promises. */
class FakeServer implements Transport {
    final List<String> methods = new ArrayList<>();
    final List<String> bodies = new ArrayList<>();
    private final int redirectStatus;

    FakeServer(int redirectStatus) {
        this.redirectStatus = redirectStatus;
    }

    @Override
    public Response send(Request request) throws IOException {
        byte[] data = new byte[0];
        if (request.body() instanceof String s) {
            data = s.getBytes(StandardCharsets.UTF_8);
        } else if (request.body() instanceof InputStream in) {
            data = in.readAllBytes();
        }

        String length = request.header("Content-Length");
        if (length != null && data.length < Integer.parseInt(length)) {
            throw new SocketTimeoutException("Read timed out");
        }
        methods.add(request.method());
        bodies.add(new String(data, StandardCharsets.UTF_8));
        return request.url().equals("/start")
                ? new Response(redirectStatus, "/end")
                : new Response(200, null);
    }
}
