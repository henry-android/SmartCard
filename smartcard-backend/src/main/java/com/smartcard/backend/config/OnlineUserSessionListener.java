package com.smartcard.backend.config;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OnlineUserSessionListener implements HttpSessionListener, HttpSessionAttributeListener {
    public static final Set<Integer> ONLINE_USER_IDS = ConcurrentHashMap.newKeySet();
    private static final java.util.concurrent.ConcurrentMap<Integer, Set<HttpSession>> USER_SESSIONS = new ConcurrentHashMap<>();

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // Không làm gì khi tạo session
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        Object userObj = session.getAttribute("loggedInUser");
        if (userObj instanceof com.smartcard.backend.entity.User user) {
            ONLINE_USER_IDS.remove(user.getId());
            removeSession(user.getId(), session);
        }
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        trackSession(event);
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
        trackSession(event);
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        Object userObj = event.getValue();
        if (userObj instanceof com.smartcard.backend.entity.User user) {
            removeSession(user.getId(), event.getSession());
        }
    }

    private void trackSession(HttpSessionBindingEvent event) {
        Object userObj = event.getSession().getAttribute("loggedInUser");
        if (userObj instanceof com.smartcard.backend.entity.User user) {
            USER_SESSIONS.computeIfAbsent(user.getId(), ignored -> ConcurrentHashMap.newKeySet())
                    .add(event.getSession());
        }
    }

    private static void removeSession(Integer userId, HttpSession session) {
        Set<HttpSession> sessions = USER_SESSIONS.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) USER_SESSIONS.remove(userId, sessions);
        }
    }

    public static void invalidateSessions(Integer userId) {
        if (userId == null) return;
        Set<HttpSession> sessions = USER_SESSIONS.remove(userId);
        if (sessions == null) return;
        for (HttpSession session : sessions) {
            try {
                session.invalidate();
            } catch (IllegalStateException ignored) {
                // Session was already invalidated.
            }
        }
        ONLINE_USER_IDS.remove(userId);
    }

    // Hàm tiện ích: gọi khi login thành công
    public static void addOnlineUser(Integer userId) {
        ONLINE_USER_IDS.add(userId);
    }
    // Hàm tiện ích: gọi khi logout
    public static void removeOnlineUser(Integer userId) {
        ONLINE_USER_IDS.remove(userId);
    }
}
