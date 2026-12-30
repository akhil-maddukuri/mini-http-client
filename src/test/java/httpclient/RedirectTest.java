package httpclient;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RedirectTest {

    private static FakeServer post(int status, Object body) throws IOException {
        FakeServer server = new FakeServer(status);
        Request request = new Request("POST", "/start");
        request.setBody(body);
        new Client(server).execute(request);
        return server;
    }

    @Test
    void replaysStringBody() throws IOException {
        assertEquals(List.of("test", "test"), post(307, "test").bodies);
    }

    @Test
    void replaysStreamBody() throws IOException {
        assertEquals(List.of("test", "test"), post(307, new SeekableStream("test")).bodies);
    }

    @Test
    void replaysPartiallyReadStreamFromStartingPosition() throws IOException {
        SeekableStream body = new SeekableStream("hello world");
        body.skip(5);
        assertEquals(List.of(" world", " world"), post(307, body).bodies);
    }

    @ParameterizedTest
    @ValueSource(ints = {301, 302, 303})
    void dropsBodyAndSwitchesToGet(int status) throws IOException {
        FakeServer server = post(status, "test");
        assertEquals(List.of("POST", "GET"), server.methods);
        assertEquals(List.of("test", ""), server.bodies);
    }
}
