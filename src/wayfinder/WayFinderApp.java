package wayfinder;

import wayfinder.service.SessionManager;
import wayfinder.ui.LoginScreen;
import wayfinder.ui.RegisterScreen;
import wayfinder.ui.admin.AdminMainWindow;
import wayfinder.ui.user.UserMainWindow;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;

public class WayFinderApp {

    private JFrame frame;
    private JPanel mainContainer;
    private CardLayout cardLayout;

    private static final String SCREEN_LOGIN    = "LOGIN";
    private static final String SCREEN_REGISTER = "REGISTER";
    private static final String SCREEN_USER     = "USER";
    private static final String SCREEN_ADMIN    = "ADMIN";

    public static void main(String[] args) {
        Theme.applyGlobalDefaults();
        SwingUtilities.invokeLater(() -> new WayFinderApp().start());
    }

    private void start() {
        frame = new JFrame("WayFinder — Your Support Community");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(Theme.WINDOW_SIZE);
        frame.setMinimumSize(new Dimension(900, 600));
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(Theme.BG_MAIN);

        showLogin();

        frame.setContentPane(mainContainer);
        frame.setVisible(true);
    }

    private void showLogin() {
        LoginScreen login = new LoginScreen(
            this::onLoginSuccess,
            this::showRegister
        );
        mainContainer.add(login, SCREEN_LOGIN);
        cardLayout.show(mainContainer, SCREEN_LOGIN);
    }

    private void showRegister() {
        RegisterScreen register = new RegisterScreen(
            this::showLogin,
            this::showLogin
        );
        mainContainer.add(register, SCREEN_REGISTER);
        cardLayout.show(mainContainer, SCREEN_REGISTER);
    }

    private void onLoginSuccess() {
        SessionManager session = SessionManager.getInstance();
        if (session.isAdmin()) {
            AdminMainWindow admin = new AdminMainWindow(this::onLogout);
            mainContainer.add(admin, SCREEN_ADMIN);
            cardLayout.show(mainContainer, SCREEN_ADMIN);
        } else {
            UserMainWindow user = new UserMainWindow(this::onLogout);
            mainContainer.add(user, SCREEN_USER);
            cardLayout.show(mainContainer, SCREEN_USER);
        }
    }

    private void onLogout() {
       
        mainContainer.removeAll();
        showLogin();
        mainContainer.revalidate();
        mainContainer.repaint();
    }
}
