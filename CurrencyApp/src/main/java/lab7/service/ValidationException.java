package lab7.service;

/**
 * Ошибка проверки введённых пользователем данных.
 * Хранит не текст, а ключ сообщения из файлов локализации (i18n/messages_*.properties),
 * чтобы сообщение показывалось на языке пользователя.
 */
public class ValidationException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String messageKey;

    public ValidationException(String messageKey) {
        super(messageKey);
        this.messageKey = messageKey;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
