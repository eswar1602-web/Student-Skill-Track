package websocket;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import model.Student;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket endpoint at /live. Every logged-in page opens one connection.
 * The server pushes two kinds of JSON messages to all connected students:
 *   {"type":"online","count":3}                       when someone connects or leaves
 *   {"type":"activity","text":"Asha updated skills"}   when a servlet calls announce()
 */
@ServerEndpoint(value = "/live", configurator = LiveEndpoint.SessionConfigurator.class)
public class LiveEndpoint {
    private static final Set<Session> SESSIONS = ConcurrentHashMap.newKeySet();
    private static final String STUDENT_KEY = "student";
    private static final String HTTP_SESSION_KEY = "httpSessionId";

    /** Copies the logged-in student from the HTTP session into the WebSocket session during the handshake. */
    public static class SessionConfigurator extends ServerEndpointConfig.Configurator {
        @Override
        public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
            Object http = request.getHttpSession();
            if (http instanceof HttpSession session) {
                Object student = session.getAttribute(STUDENT_KEY);
                if (student != null) {
                    config.getUserProperties().put(STUDENT_KEY, student);
                    config.getUserProperties().put(HTTP_SESSION_KEY, session.getId());
                }
            }
        }
    }

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) throws IOException {
        Object student = config.getUserProperties().remove(STUDENT_KEY);
        Object httpSessionId = config.getUserProperties().remove(HTTP_SESSION_KEY);
        if (!(student instanceof Student)) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Login required"));
            return;
        }
        session.getUserProperties().put(STUDENT_KEY, student);
        session.getUserProperties().put(HTTP_SESSION_KEY, httpSessionId);
        SESSIONS.add(session);
        broadcastOnlineCount();
    }

    @OnClose
    public void onClose(Session session) {
        if (SESSIONS.remove(session)) broadcastOnlineCount();
    }

    @OnError
    public void onError(Session session, Throwable error) {
        onClose(session);
    }

    /** Called from servlets to tell every other connected student what just happened. */
    public static void announce(Student actor, String action) {
        String text = firstName(actor.getName()) + " " + action;
        String json = "{\"type\":\"activity\",\"text\":\"" + escape(text) + "\"}";
        for (Session s : SESSIONS) {
            Object who = s.getUserProperties().get(STUDENT_KEY);
            if (who instanceof Student other && other.getId() == actor.getId()) continue; // don't notify yourself
            send(s, json);
        }
    }

    /** Called when an HTTP session ends (logout or timeout): drop the sockets that belonged to it. */
    public static void closeForHttpSession(String httpSessionId) {
        boolean removed = false;
        for (Session s : SESSIONS) {
            if (!httpSessionId.equals(s.getUserProperties().get(HTTP_SESSION_KEY))) continue;
            removed |= SESSIONS.remove(s);
            try { s.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Signed out")); }
            catch (IOException | IllegalStateException ignored) { }
        }
        if (removed) broadcastOnlineCount();
    }

    private static void broadcastOnlineCount() {
        long count = SESSIONS.stream()
                .map(s -> ((Student) s.getUserProperties().get(STUDENT_KEY)).getId())
                .distinct().count(); // count students, not open tabs
        String json = "{\"type\":\"online\",\"count\":" + count + "}";
        for (Session s : SESSIONS) send(s, json);
    }

    private static void send(Session s, String json) {
        if (!s.isOpen()) { SESSIONS.remove(s); return; }
        // Basic remote is not thread-safe per session; serialise sends on that session.
        synchronized (s) {
            try { s.getBasicRemote().sendText(json); }
            catch (IOException | IllegalStateException e) { SESSIONS.remove(s); }
        }
    }

    private static String firstName(String name) {
        if (name == null || name.isBlank()) return "A student";
        return name.trim().split("\\s+")[0];
    }

    private static String escape(String text) {
        StringBuilder out = new StringBuilder(text.length() + 8);
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '<' -> out.append("\\u003c");
                default -> { if (c < 0x20) out.append(String.format("\\u%04x", (int) c)); else out.append(c); }
            }
        }
        return out.toString();
    }
}
