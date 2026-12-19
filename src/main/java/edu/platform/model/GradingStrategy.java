package edu.platform.model;

/** Strategy үлгісі: бағаны әртүрлі шкала бойынша түрлендіру. */
public interface GradingStrategy {
    String name();
    String convert(Gradable gradable);
}
