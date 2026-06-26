package wayfinder.service;

import wayfinder.data.Database;
import wayfinder.model.User;
import wayfinder.util.PasswordUtil;

public class AuthService {
    private final Database db = Database.getInstance();
    private final SessionManager session = SessionManager.getInstance();

    public User login(String username, String password) {
        User user = db.getUserByUsername(username);
        if (user == null) return null;
        if (!user.isActive()) return null;
        if (!PasswordUtil.verify(password, user.getPasswordHash())) return null;
        session.login(user);
        return user;
    }

    public record RegisterResult(boolean success, String message) {}

    public RegisterResult register(String username, String email, String password,
                                   String name, String location) {
        if (username == null || username.isBlank())
            return new RegisterResult(false, "Username is required.");
        if (email == null || email.isBlank() || !email.contains("@"))
            return new RegisterResult(false, "A valid email is required.");
        if (password == null || password.length() < 6)
            return new RegisterResult(false, "Password must be at least 6 characters.");
        if (name == null || name.isBlank())
            return new RegisterResult(false, "Full name is required.");
        if (db.usernameExists(username))
            return new RegisterResult(false, "Username already taken.");
        if (db.emailExists(email))
            return new RegisterResult(false, "Email already registered.");

        String id = db.nextUserId();
        User user = new User(id, username, email, PasswordUtil.hash(password), name, location, false);
        db.saveUser(user);
        return new RegisterResult(true, "Account created successfully!");
    }

    public void logout() { session.logout(); }
}
