package websocket;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/** Closes a student's live sockets when their HTTP session is invalidated or times out. */
@WebListener
public class LiveSessionListener implements HttpSessionListener {
    @Override public void sessionDestroyed(HttpSessionEvent event) {
        LiveEndpoint.closeForHttpSession(event.getSession().getId());
    }
}
