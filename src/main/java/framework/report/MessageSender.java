package framework.report;

import java.io.IOException;

/** Sends one text message somewhere: a chat webhook, a file, a test's mock. */
public interface MessageSender {
    void send(String text) throws IOException;
}
