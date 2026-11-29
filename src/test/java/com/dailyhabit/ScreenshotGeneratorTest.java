package com.dailyhabit;

import com.dailyhabit.controller.LoginController;
import com.dailyhabit.model.User;
import com.dailyhabit.view.DashboardFrame;
import com.dailyhabit.view.LoginFrame;
import com.dailyhabit.view.RegisterFrame;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class ScreenshotGeneratorTest {

    @Test
    public void generateScreenshots() throws Exception {
        File dir = new File("screenshots");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 1. LoginFrame
        LoginFrame loginFrame = new LoginFrame();
                loginFrame.doLayout();
        saveComponentScreenshot(loginFrame, "screenshots/01_login_screen.png");
        loginFrame.dispose();

        // 2. RegisterFrame
        RegisterFrame registerFrame = new RegisterFrame();
                registerFrame.doLayout();
        saveComponentScreenshot(registerFrame, "screenshots/02_register_screen.png");
        registerFrame.dispose();

        // 3. DashboardFrame
        User demoUser = new User(1, "Pandhu Arya", "pandhuarya", "hash", null);
        LoginController.setCurrentUser(demoUser);
        DashboardFrame dashboardFrame = new DashboardFrame();
                dashboardFrame.doLayout();
        saveComponentScreenshot(dashboardFrame, "screenshots/03_dashboard_screen.png");
        dashboardFrame.dispose();
    }

    private void saveComponentScreenshot(Window window, String filePath) {
        try {
            window.addNotify();
            window.validate();
            int w = Math.max(window.getWidth(), 300);
            int h = Math.max(window.getHeight(), 200);
            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            window.paint(g2);
            g2.dispose();
            ImageIO.write(image, "png", new File(filePath));
            System.out.println("Screenshot saved to: " + filePath);
        } catch (Exception e) {
            System.err.println("Could not capture screenshot: " + e.getMessage());
        }
    }
}
