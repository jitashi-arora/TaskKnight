package com.taskknight.service;

import com.taskknight.dao.UserDAO;
import com.taskknight.model.User;
import java.time.LocalDate;

public class StreakService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Logic to calculate the daily streak.
     * Returns true if the streak was updated.
     */
    public boolean processStreak(User user) {
        String today = LocalDate.now().toString(); // "YYYY-MM-DD"
        String lastLogin = user.getLastLoginDate();

        // 1. First time ever logging in
        if (lastLogin == null) {
            user.setCurrentStreak(1);
            user.setLastLoginDate(today);
            userDAO.updateStreak(user.getId(), 1, today);
            return true;
        }

        // 2. Already logged in today - do nothing
        if (lastLogin.equals(today)) {
            return false;
        }

        LocalDate lastDate = LocalDate.parse(lastLogin);
        LocalDate yesterday = LocalDate.now().minusDays(1);

        if (lastDate.equals(yesterday)) {
            // 3. Logged in yesterday - STREAK INCREASES!
            int newStreak = user.getCurrentStreak() + 1;
            user.setCurrentStreak(newStreak);
            user.setLastLoginDate(today);
            userDAO.updateStreak(user.getId(), newStreak, today);
            System.out.println("[Streak] Fire grows! Day " + newStreak);
        } else {
            // 4. Missed a day - STREAK RESET
            user.setCurrentStreak(1);
            user.setLastLoginDate(today);
            userDAO.updateStreak(user.getId(), 1, today);
            System.out.println("[Streak] Oh no! Streak reset to 1.");
        }

        return true;
    }
}