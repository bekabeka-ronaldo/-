package edu.platform.util;

import edu.platform.exception.ValidationException;
import java.util.regex.Pattern;

/** Енгізілген деректерді тексеру. */
public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validator() {}

    public static void requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty())
            throw new ValidationException("«" + fieldName + "» өрісі бос болмауы керек");
    }

    public static void requireEmail(String email) throws ValidationException {
        requireText(email, "Email");
        if (!EMAIL.matcher(email.trim()).matches())
            throw new ValidationException("Email пішімі қате");
    }

    public static void requirePassword(String password) throws ValidationException {
        if (password == null || password.length() < 6)
            throw new ValidationException("Құпиясөз кемінде 6 таңбадан тұруы керек");
    }
}
