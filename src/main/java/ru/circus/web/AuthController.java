package ru.circus.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.circus.dto.RegistrationForm;
import ru.circus.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;
    private final RegistrationChecker registrationChecker;

    public AuthController(UserService userService, RegistrationChecker registrationChecker) {
        this.userService = userService;
        this.registrationChecker = registrationChecker;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(@ModelAttribute("registration") RegistrationForm form) {
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") RegistrationForm form, BindingResult result,
                           RedirectAttributes redirect) {
        registrationChecker.check(form, result);
        if (result.hasErrors()) {
            return "register";
        }
        userService.register(form);
        redirect.addFlashAttribute("message", "Пользователь " + form.getUsername() + " зарегистрирован, войдите");
        return "redirect:/login";
    }
}
