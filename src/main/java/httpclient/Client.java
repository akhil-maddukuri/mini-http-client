package httpclient;

import java.io.IOException;

public class Client {
    private static final int MAX_REDIRECTS = 10;

    private final Transport transport;

    public Client(Transport transport) {
        this.transport = transport;
    }

    public Response execute(Request request) throws IOException {
        Response response = transport.send(request);
        for (int hops = 0; hops < MAX_REDIRECTS && isRedirect(response.status()); hops++) {
            request = redirected(request, response);
            response = transport.send(request);
        }
        return response;
    }

    private Request redirected(Request request, Response response) {
        Request next = request.copy();
        next.setUrl(response.location());

        if (response.status() <= 303) {
            next.setMethod("GET");
            next.dropBody();
        } else if (next.bodyStart() != null) {
            ((SeekableStream) next.body()).seek(next.bodyStart());
        }
        return next;
    }

    private boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
    }
}
