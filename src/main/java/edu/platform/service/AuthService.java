package edu.platform.service;

import edu.platform.dao.UserDao;
import edu.platform.exception.*;
import edu.platform.model.Role;
import edu.platform.model.User;
import edu.platform.util.*;

/** Тіркелу және жүйеге кіру логикасы. */
public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) { this.userDao = userDao; }

    public User register(String fullName, String email, String password, Role role, String extra)
            throws EduException {
        Validator.requireText(fullName, "Аты-жөні");
        Validator.requireEmail(email);
        Validator.requirePassword(password);
        Validator.requireText(extra, role == Role.STUDENT ? "Топ" : "Кафедра");
        if (userDao.findByEmail(email.trim()).isPresent())
            throw new ValidationException("Бұл email бұрын тіркелген");
        User user = UserFactory.create(role, 0, fullName.trim(), email.trim(),
                PasswordUtil.hash(password), extra.trim());
        return userDao.save(user);
    }

    public User login(String email, String password) throws EduException {
        Validator.requireText(email, "Email");
        Validator.requireText(password, "Құпиясөз");
        User user = userDao.findByEmail(email.trim())
                .orElseThrow(() -> new AuthenticationException("Email немесе құпиясөз қате"));
        if (!PasswordUtil.verify(password, user.getPasswordHash()))
            throw new AuthenticationException("Email немесе құпиясөз қате");
        return user;
    }
}
