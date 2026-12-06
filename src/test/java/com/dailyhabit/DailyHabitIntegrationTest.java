package com.dailyhabit;

import com.dailyhabit.config.DatabaseConnection;
import com.dailyhabit.model.*;
import com.dailyhabit.service.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DailyHabitIntegrationTest {

    private static AuthService authService;
    private static HabitService habitService;
    private static ProgressService progressService;
    private static StatisticsService statisticsService;

    private static User testUser1;
    private static User testUser2;
    private static Habit dailyHabit;
    private static Habit weeklyHabit;
    private static Category testCategory;

    @BeforeAll
    public static void setup() {
        authService = new AuthService();
        habitService = new HabitService();
        progressService = new ProgressService();
        statisticsService = new StatisticsService();
    }

    @Test
    @Order(1)
    public void testDatabaseConnection() {
        boolean connected = DatabaseConnection.getInstance().testConnection();
        assertTrue(connected, "Database connection must succeed");
    }

    @Test
    @Order(2)
    public void testUserRegistrationAndAuth() throws Exception {
        String u1 = "tester_" + System.currentTimeMillis();
        testUser1 = authService.register("Test User One", u1, "password123");
        assertNotNull(testUser1);
        assertTrue(testUser1.getId() > 0);
        assertEquals("Test User One", testUser1.getName());

        // Verify login
        User loggedIn = authService.login(u1, "password123");
        assertNotNull(loggedIn);
        assertEquals(testUser1.getId(), loggedIn.getId());

        // Verify wrong password fails
        assertThrows(IllegalArgumentException.class, () -> {
            authService.login(u1, "wrongpassword");
        });

        // Register second user for isolation test
        String u2 = "tester2_" + System.currentTimeMillis();
        testUser2 = authService.register("Test User Two", u2, "secret456");
        assertNotNull(testUser2);
        assertTrue(testUser2.getId() > 0);
    }

    @Test
    @Order(3)
    public void testCategoriesLoaded() throws Exception {
        List<Category> categories = habitService.getAllCategories();
        assertNotNull(categories);
        assertFalse(categories.isEmpty(), "Categories should contain default entries");
        testCategory = categories.get(0);
        assertNotNull(testCategory.getName());
    }

    @Test
    @Order(4)
    public void testCreateHabitsAndPolymorphism() throws Exception {
        // Create DailyHabit
        dailyHabit = habitService.createHabit(
                testUser1.getId(),
                "Minum 2L Air",
                "Menjaga hidrasi harian",
                testCategory.getId(),
                "DAILY",
                3
        );
        assertNotNull(dailyHabit);
        assertEquals("DAILY", dailyHabit.getHabitType());
        assertInstanceOf(DailyHabit.class, dailyHabit);

        // Create WeeklyHabit
        weeklyHabit = habitService.createHabit(
                testUser1.getId(),
                "Olahraga Gym",
                "Workout mingguan",
                testCategory.getId(),
                "WEEKLY",
                4
        );
        assertNotNull(weeklyHabit);
        assertEquals("WEEKLY", weeklyHabit.getHabitType());
        assertInstanceOf(WeeklyHabit.class, weeklyHabit);

        // Test Polymorphism via parent class Habit reference
        Habit h1 = dailyHabit;
        Habit h2 = weeklyHabit;

        // Initially 0 completions
        h1.setCompletedCount(0);
        h1.setCompletedToday(false);
        assertEquals(0.0, h1.getProgress());

        h2.setCompletedCount(2); // 2 out of target 4
        assertEquals(50.0, h2.getProgress(), 0.01);
    }

    @Test
    @Order(5)
    public void testHabitCanBeCompletedUpToItsDailyTarget() throws Exception {
        LocalDate today = LocalDate.now();

        assertTrue(habitService.completeHabit(dailyHabit.getIdHabit(), testUser1.getId(), today));
        assertTrue(habitService.completeHabit(dailyHabit.getIdHabit(), testUser1.getId(), today));

        Habit partial = habitService.getHabitById(dailyHabit.getIdHabit(), testUser1.getId());
        assertFalse(partial.isCompletedToday());
        assertEquals(2, partial.getCompletedCount());
        assertEquals(200.0 / 3.0, partial.getProgress(), 0.01);

        assertTrue(habitService.completeHabit(dailyHabit.getIdHabit(), testUser1.getId(), today));
        assertThrows(IllegalStateException.class, () -> {
            habitService.completeHabit(dailyHabit.getIdHabit(), testUser1.getId(), today);
        }, "Completions should stop when the daily target is reached");

        Habit reloaded = habitService.getHabitById(dailyHabit.getIdHabit(), testUser1.getId());
        assertTrue(reloaded.isCompletedToday());
        assertEquals(100.0, reloaded.getProgress(), 0.01);

        boolean undone = habitService.undoCompletion(dailyHabit.getIdHabit(), testUser1.getId(), today);
        assertTrue(undone);
        Habit afterUndo = habitService.getHabitById(dailyHabit.getIdHabit(), testUser1.getId());
        assertFalse(afterUndo.isCompletedToday());
        assertEquals(2, afterUndo.getCompletedCount());

        habitService.completeHabit(dailyHabit.getIdHabit(), testUser1.getId(), today);
    }

    @Test
    @Order(6)
    public void testUserDataIsolation() throws Exception {
        // User 2 should NOT see User 1's habits
        List<Habit> user2Habits = habitService.getHabitsByUser(testUser2.getId(), false);
        assertTrue(user2Habits.isEmpty(), "User 2 should not see User 1's habits");

        // User 2 should NOT be able to delete User 1's habit
        boolean deleted = habitService.deleteHabit(dailyHabit.getIdHabit(), testUser2.getId());
        assertFalse(deleted, "User 2 must not be able to delete User 1's habit");
    }

    @Test
    @Order(7)
    public void testHistoryAndStatistics() throws Exception {
        List<HabitLog> logs = habitService.getHistoryLogs(testUser1.getId(), null, null, null);
        assertNotNull(logs);
        assertFalse(logs.isEmpty());

        int total = statisticsService.getTotalCompletions(testUser1.getId());
        assertTrue(total >= 1);

        StatisticsService.StreakInfo streak = statisticsService.calculateStreaks(testUser1.getId());
        assertNotNull(streak);
        assertTrue(streak.getCurrentStreak() >= 1);
        assertTrue(streak.getLongestStreak() >= 1);

        String consistent = statisticsService.getMostConsistentHabitName(testUser1.getId());
        assertNotNull(consistent);
        assertTrue(consistent.contains(dailyHabit.getNamaHabit()));
    }

    @Test
    @Order(8)
    public void testUpdateAndDeleteHabit() throws Exception {
        weeklyHabit.setNamaHabit("Olahraga Renang");
        weeklyHabit.setTarget(5);
        boolean updated = habitService.updateHabit(weeklyHabit);
        assertTrue(updated);

        Habit reloaded = habitService.getHabitById(weeklyHabit.getIdHabit(), testUser1.getId());
        assertEquals("Olahraga Renang", reloaded.getNamaHabit());
        assertEquals(5, reloaded.getTarget());

        // Delete weekly habit
        boolean deleted = habitService.deleteHabit(weeklyHabit.getIdHabit(), testUser1.getId());
        assertTrue(deleted);

        Habit afterDelete = habitService.getHabitById(weeklyHabit.getIdHabit(), testUser1.getId());
        assertNull(afterDelete);
    }
}
