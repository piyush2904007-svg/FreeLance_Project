package com.marketplace.service;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.Message;
import com.marketplace.model.Notification;
import com.marketplace.model.Project;
import com.marketplace.model.User;
import com.marketplace.repository.MessageRepository;
import com.marketplace.repository.NotificationRepository;
import com.marketplace.repository.ProjectRepository;
import com.marketplace.repository.UserRepository;
import com.marketplace.util.ValidationUtil;

import java.util.List;

/**
 * Service managing in-app notifications and messaging between project participants.
 */
public class CommunicationService {

    private final NotificationRepository notificationRepository;
    private final MessageRepository messageRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public CommunicationService(NotificationRepository notificationRepository,
                                MessageRepository messageRepository,
                                ProjectRepository projectRepository,
                                UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.messageRepository = messageRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public CommunicationService() {
        this(new NotificationRepository(), new MessageRepository(), new ProjectRepository(), new UserRepository());
    }

    public Notification sendNotification(int userId, String message) {
        ValidationUtil.requireNonBlank(message, "Notification message");
        Notification notification = new Notification(userId, message.trim());
        return notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(int userId) {
        return notificationRepository.findByUserId(userId);
    }

    public void markNotificationRead(int userId, int notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (n.getUserId() != userId) {
            throw new AuthorizationException("Cannot mark another user's notification as read.");
        }
        notificationRepository.markAsRead(notificationId);
    }

    /**
     * Sends a direct message inside a project context.
     * Allowed only between project client and the hired freelancer.
     */
    public Message sendMessage(int senderId, int projectId, String content) {
        ValidationUtil.requireNonBlank(content, "Message content");

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));

        if (project.getHiredFreelancerId() == null) {
            throw new ValidationException("Messaging is only available after a freelancer is hired.");
        }

        int receiverId;
        if (senderId == project.getClientId()) {
            receiverId = project.getHiredFreelancerId();
        } else if (senderId == project.getHiredFreelancerId()) {
            receiverId = project.getClientId();
        } else {
            throw new AuthorizationException("Only the project client and the hired freelancer can exchange messages.");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        Message message = new Message(projectId, senderId, receiverId, content.trim());
        Message saved = messageRepository.save(message);

        // Notify recipient
        sendNotification(receiverId, String.format("New message from %s on project '%s'",
                sender.getFullName(), project.getTitle()));

        return saved;
    }

    public List<Message> getProjectMessages(int requesterId, int projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        boolean isClient = project.getClientId() == requesterId;
        boolean isFreelancer = project.getHiredFreelancerId() != null && project.getHiredFreelancerId() == requesterId;

        if (!isClient && !isFreelancer) {
            User user = userRepository.findById(requesterId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (user.getRole() != com.marketplace.model.Role.ADMIN) {
                throw new AuthorizationException("Access denied to project messages.");
            }
        }

        return messageRepository.findByProject(projectId);
    }
}
