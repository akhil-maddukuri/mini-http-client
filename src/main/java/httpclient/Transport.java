package httpclient;

import java.io.IOException;

public interface Transport {
    Response send(Request request) throws IOException;
}
