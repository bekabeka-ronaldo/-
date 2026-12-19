package edu.platform.service;

import edu.platform.model.Assignment;
import edu.platform.model.User;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Көпағындылық + Observer: фондық ағын әр 30 секунд сайын студенттің
 * жақындап келе жатқан тапсыру мерзімдерін тексеріп, тыңдаушыға хабарлайды.
 */
public class NotificationService {
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "deadline-checker");
        t.setDaemon(true);
        return t;
    });
    private final AssignmentService assignmentService;

    public NotificationService(AssignmentService assignmentService) { this.assignmentService = assignmentService; }

    public void start(User student, Consumer<List<Assignment>> listener) {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                listener.accept(assignmentService.upcomingDeadlines(student, 2));
            } catch (Exception ignored) {
                // келесі тексеруде қайталанады
            }
        }, 0, 30, TimeUnit.SECONDS);
    }

    public void stop() { scheduler.shutdownNow(); }
}
