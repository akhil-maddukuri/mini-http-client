package httpclient;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Request {
    private String method;
    private String url;
    private Map<String, String> headers = new HashMap<>();
    private Object body; // String or InputStream
    private Long bodyStart; // set only when the body is seekable

    public Request(String method, String url) {
        this.method = method;
        this.url = url;
    }

    public void setBody(Object body) {
        this.body = body;
        if (body instanceof String s) {
            headers.put("Content-Length", String.valueOf(s.getBytes(StandardCharsets.UTF_8).length));
        } else if (body instanceof SeekableStream s) {
            bodyStart = s.tell();
            headers.put("Content-Length", String.valueOf(s.available()));
        } else if (body != null) {
            headers.put("Transfer-Encoding", "chunked");
        }
    }

    Request copy() {
        Request r = new Request(method, url);
        r.headers = new HashMap<>(headers);
        r.body = body;
        return r;
    }

    void dropBody() {
        body = null;
        headers.remove("Content-Length");
        headers.remove("Transfer-Encoding");
    }

    void setMethod(String method) {
        this.method = method;
    }

    void setUrl(String url) {
        this.url = url;
    }

    Long bodyStart() {
        return bodyStart;
    }

    public String method() {
        return method;
    }

    public String url() {
        return url;
    }

    public Object body() {
        return body;
    }

    public String header(String name) {
        return headers.get(name);
    }
}
