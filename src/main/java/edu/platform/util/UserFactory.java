package edu.platform.util;

import edu.platform.model.*;

/** Factory үлгісі: рөлге қарай керекті User ұрпағын жасайды. */
public final class UserFactory {
    private UserFactory() {}

    public static User create(Role role, int id, String name, String email, String hash, String extra) {
        return switch (role) {
            case STUDENT -> new Student(id, name, email, hash, extra);
            case TEACHER -> new Teacher(id, name, email, hash, extra);
        };
    }
}
