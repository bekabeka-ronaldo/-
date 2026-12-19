package edu.platform.model;

/**
 * Абстрактілі пайдаланушы класы (абстракция + мұрагерлік).
 * Өрістер private — инкапсуляция, қолжетімділік getter/setter арқылы.
 */
public abstract class User {
    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String extraInfo;   // студент үшін - топ, оқытушы үшін - кафедра

    protected User(int id, String fullName, String email, String passwordHash, String extraInfo) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.extraInfo = extraInfo;
    }

    /** Полиморфизм: әр ұрпақ өз рөлін қайтарады. */
    public abstract Role getRole();

    /** Полиморфизм: қосымша ақпараттың белгісі әр класта әртүрлі. */
    public abstract String getExtraLabel();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getExtraInfo() { return extraInfo; }
    public void setExtraInfo(String extraInfo) { this.extraInfo = extraInfo; }

    @Override
    public String toString() { return fullName + " (" + getRole().getTitle() + ")"; }
}
