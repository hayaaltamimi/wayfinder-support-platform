package wayfinder.ui;

import wayfinder.service.SessionManager;
import wayfinder.ui.admin.AdminMainWindow;
import wayfinder.ui.user.UserMainWindow;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {
    private static final String CARD_LOGIN    = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";
    private static final String CARD_USER     = "USER";
    private static final String CARD_ADMIN    = "ADMIN";

    private final JPanel cards;
    private final CardLayout cardLayout;

    public MainApp() {
        super("WayFinder — Your Support Community");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Theme.WINDOW_SIZE);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        buildCards();
        add(cards);
        showLogin();
    }

    private void buildCards() {
        // Login
        LoginScreen login = new LoginScreen(
            this::onLoginSuccess,
            () -> showCard(CARD_REGISTER)
        );
        cards.add(login, CARD_LOGIN);

        // Register
        RegisterScreen register = new RegisterScreen(
            () -> showCard(CARD_LOGIN),
            () -> showCard(CARD_LOGIN)
        );
        cards.add(register, CARD_REGISTER);
    }

    private void onLoginSuccess() {
        SessionManager session = SessionManager.getInstance();
        if (session.isAdmin()) {
            AdminMainWindow adminWindow = new AdminMainWindow(this::showLogin);
            cards.add(adminWindow, CARD_ADMIN);
            showCard(CARD_ADMIN);
        } else {
            UserMainWindow userWindow = new UserMainWindow(this::showLogin);
            cards.add(userWindow, CARD_USER);
            showCard(CARD_USER);
        }
    }

    private void showLogin() {
        // Rebuild login fresh
        cards.removeAll();
        buildCards();
        showCard(CARD_LOGIN);
    }

    private void showCard(String name) {
        cardLayout.show(cards, name);
        cards.revalidate();
        cards.repaint();
    }

    public static void main(String[] args) {
        Theme.applyGlobalDefaults();
        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}
