package ru.ris.hotelapp.domain.model;

/**
 * Быстрые темы обращения гостя в службу отеля (отображаются в UI как крупные кнопки).
 */
public enum GuestHelpCategory {
    TOWELS("Полотенца и вода"),
    HOUSEKEEPING("Уборка номера"),
    MAINTENANCE("Что-то не работает"),
    NOISE("Шум, покой"),
    CHECKOUT("Выезд и продление"),
    OTHER("Другое");

    private final String shortTitle;

    GuestHelpCategory(String shortTitle) {
        this.shortTitle = shortTitle;
    }

    public String getShortTitle() {
        return shortTitle;
    }

    public String buildSubject() {
        return "Запрос из номера: " + shortTitle;
    }
}
