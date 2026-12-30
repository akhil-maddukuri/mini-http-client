# mini-http-client

A small HTTP client that follows redirects.

Requires Java 17+ and Maven. Run the tests with `mvn test`.

## Bug report

A POST with a plain string body survives a 307 redirect, but the same POST with a
seekable stream body fails with `Read timed out`.

Expected:

- All tests pass without editing anything under `src/test`.
- A partly read stream resends only the bytes from where it was when the request was made.
- 301, 302 and 303 redirects keep dropping the body.
