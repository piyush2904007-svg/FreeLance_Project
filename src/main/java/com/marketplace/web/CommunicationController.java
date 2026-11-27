package com.marketplace.web;

import com.marketplace.model.Message;
import com.marketplace.model.Notification;
import com.marketplace.model.User;
import com.marketplace.security.SessionManager;
import com.marketplace.service.CommunicationService;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

/**
 * REST controller for in-app messaging and user notifications.
 */
public class CommunicationController {

    private final CommunicationService communicationService;

    public CommunicationController(CommunicationService communicationService) {
        this.communicationService = communicationService;
    }

    public CommunicationController() {
        this(new CommunicationService());
    }

    public void sendMessage(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, String> body = ctx.bodyAsClass(Map.class);
        String content = body.get("content");

        Message msg = communicationService.sendMessage(user.getId(), projectId, content);
        ctx.status(201).json(msg);
    }

    public void getProjectMessages(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        List<Message> list = communicationService.getProjectMessages(user.getId(), projectId);
        ctx.json(list);
    }

    public void getNotifications(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        List<Notification> list = communicationService.getUserNotifications(user.getId());
        ctx.json(list);
    }

    public void markNotificationRead(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int notificationId = Integer.parseInt(ctx.pathParam("id"));
        communicationService.markNotificationRead(user.getId(), notificationId);
        ctx.json(Map.of("message", "Marked as read"));
    }
}
