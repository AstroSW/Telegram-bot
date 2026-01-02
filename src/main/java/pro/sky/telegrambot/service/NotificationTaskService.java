package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {
    private final NotificationTaskRepository repository;
    private static final Pattern PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})\\s+(.+)");
    private static final DateTimeFormatter FORMatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public NotificationTaskService(NotificationTaskRepository repository) {
        this.repository = repository;
    }

    Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);

    @Transactional
    public NotificationTask createTaskFromMessage(String message, Long chatId) {
        logger.info("Обработка сообщения: {}", message);

        Matcher matcher = PATTERN.matcher(message);
        if (!matcher.find()) {
            return null;
        }

        String dateTimeStr = matcher.group(1);
        String text = matcher.group(2);

        try {
            LocalDateTime scheduledTime = LocalDateTime.parse(dateTimeStr, FORMatter);

            NotificationTask task = new NotificationTask();
            task.setChatId(chatId);
            task.setMessageText(text);
            task.setScheduledTime(scheduledTime);

            logger.info("Подготовка к сохранению задачи: chatId={}, text={}, scheduledTime={}",
                    chatId, text, scheduledTime);

            return repository.save(task);

        } catch (DateTimeException e) {
            logger.error("Ошибка парсинга даты: {}, ошибка: {}", dateTimeStr, e.getMessage());
        } catch (Exception e) {
            logger.error("Неожиданная ошибка при сохранении задачи: ", e);
        }
        return null;
    }
}