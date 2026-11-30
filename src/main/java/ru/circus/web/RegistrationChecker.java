package ru.circus.web;

import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import ru.circus.dto.RegistrationForm;
import ru.circus.service.UserService;

@Component
public class RegistrationChecker {

    private final UserService userService;

    public RegistrationChecker(UserService userService) {
        this.userService = userService;
    }

    public void check(RegistrationForm form, BindingResult result) {
        if (!result.hasFieldErrors("username") && userService.exists(form.getUsername())) {
            result.rejectValue("username", "taken", "Такой логин уже занят");
        }
        if (form.getPassword() != null && !form.getPassword().equals(form.getPasswordConfirm())) {
            result.rejectValue("passwordConfirm", "mismatch", "Пароли не совпадают");
        }
    }
}
