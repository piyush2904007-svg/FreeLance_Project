package com.marketplace.service;

import com.marketplace.exception.AuthenticationException;
import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.repository.UserRepository;
import com.marketplace.util.ValidationUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/**
 * Service managing user authentication, profiles, and administration.
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserService() {
        this(new UserRepository());
    }

    /**
     * Registers a new user with BCrypt password hashing.
     */
    public User register(String username, String password, Role role, String fullName, String email) {
        ValidationUtil.validateUsername(username);
        ValidationUtil.validatePassword(password);
        ValidationUtil.validateEmail(email);
        ValidationUtil.requireNonBlank(fullName, "Full name");
        if (role == null) {
            throw new ValidationException("Role must be specified.");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new ValidationException("Username '" + username + "' is already taken.");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ValidationException("Email '" + email + "' is already registered.");
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(10));
        User user;
        if (role == Role.CLIENT) {
            user = new Client(username, hashedPassword, fullName, email);
        } else if (role == Role.FREELANCER) {
            user = new Freelancer(username, hashedPassword, fullName, email, 0.0);
        } else {
            user = new Admin(username, hashedPassword, fullName, email);
        }

        return userRepository.save(user);
    }

    /**
     * Authenticates a user and verifies they are not blocked.
     */
    public User authenticate(String username, String password) {
        ValidationUtil.requireNonBlank(username, "Username");
        ValidationUtil.requireNonBlank(password, "Password");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }

        if (user.isBlocked()) {
            throw new AuthorizationException("Account is suspended. Please contact platform administrator.");
        }

        return user;
    }

    public User getUserById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Updates profile details.
     */
    public User updateProfile(int userId, String fullName, String email, String bio,
                              Double hourlyRate, String skillsCsv, String portfolioUrl) {
        User user = getUserById(userId);
        if (fullName != null && !fullName.isBlank()) {
            user.setFullName(fullName.trim());
        }
        if (email != null && !email.isBlank()) {
            ValidationUtil.validateEmail(email);
            user.setEmail(email.trim());
        }
        if (bio != null) {
            user.setBio(bio.trim());
        }

        if (user instanceof Freelancer freelancer) {
            if (hourlyRate != null) {
                if (hourlyRate < 0) throw new ValidationException("Hourly rate cannot be negative.");
                freelancer.setHourlyRate(hourlyRate);
            }
            if (skillsCsv != null) {
                freelancer.setSkillsFromCsv(skillsCsv);
            }
            if (portfolioUrl != null) {
                freelancer.setPortfolioUrl(portfolioUrl.trim());
            }
        }

        userRepository.update(user);
        return user;
    }

    /**
     * Administrative block/unblock action.
     */
    public void setUserBlockedStatus(int adminUserId, int targetUserId, boolean blocked) {
        User admin = getUserById(adminUserId);
        if (admin.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Only administrators can modify user block status.");
        }
        if (adminUserId == targetUserId && blocked) {
            throw new ValidationException("Administrators cannot block their own account.");
        }
        User target = getUserById(targetUserId);
        userRepository.updateBlockedStatus(target.getId(), blocked);
    }
}
