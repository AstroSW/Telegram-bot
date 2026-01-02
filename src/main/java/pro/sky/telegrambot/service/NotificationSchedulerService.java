package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationSchedulerService {
    private final NotificationTaskRepository repository;
    private final TelegramBot telegramBot;

    public NotificationSchedulerService(NotificationTaskRepository repository, TelegramBot telegramBot) {
        this.repository = repository;
        this.telegramBot = telegramBot;
    }

    Logger logger = LoggerFactory.getLogger(NotificationSchedulerService.class);

    @Scheduled(cron = "0 0/1 * * * *")
    public void checkAndSendNotifications() {
        LocalDateTime currentMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        List<NotificationTask> tasks = repository.findPendingTasksForCurrentMinute(currentMinute);
        for (NotificationTask task : tasks) {
            try {
                telegramBot.execute(new SendMessage(task.getChatId(), task.getMessageText()));
                repository.save(task);
                logger.info("Отправлено уведомление " + task.getId());
            } catch (Exception e) {
                logger.error("Ошибка отправки уведомления " + task.getId() + ": " + e.getMessage());
                repository.save(task);
            }
        }
    }
}
