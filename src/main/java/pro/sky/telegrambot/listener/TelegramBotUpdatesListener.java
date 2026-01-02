package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.service.NotificationTaskService;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskService notificationTaskService;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
        logger.info("Telegram bot updates listener initializad");
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            try {
                logger.info("Processing update: {}", update);

                if (update.message() != null && update.message().text() != null) {
                    String messageText = update.message().text();
                    Long chatId = update.message().chat().id();

                    if ("/start".equals(messageText)) {
                        String userName = update.message().chat().firstName();
                        String welcomeMessage = "Привет, " + (userName != null ? userName : "друг!") + "\n" +
                                "Я ваш телеграм-бот. Чем могу помочь?";
                        SendMessage message = new SendMessage(chatId, welcomeMessage);
                        telegramBot.execute(message);

                        logger.info("Sent welcome message to chatId: {}", chatId);
                    } else {
                        NotificationTask task = notificationTaskService.createTaskFromMessage(messageText, chatId);
                        if (task != null) {
                            String response = "Напоминание сохранено!\n" +
                                    "Дата: " + task.getScheduledTime() + "\n" +
                                    "Текст: " + task.getMessageText();
                            SendMessage responseMessage = new SendMessage(chatId, response);
                            telegramBot.execute(responseMessage);
                            logger.info("Created notification task for chatId={}, id={}\n", chatId, task.getId());
                        } else {
                            String errorMessage = "Не удалось создать напоминание.\n" +
                                    "Формат: ДД.ММ.ГГГГ ЧЧ:ММ текст напоминания\\n";
                            SendMessage errorMessageObj = new SendMessage(chatId, errorMessage);
                            telegramBot.execute(errorMessageObj);
                            logger.warn("Failed to create notification task for chatId={}, message='{}'", chatId, messageText);
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("Error processing update: {}", e.getMessage(), e);
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
