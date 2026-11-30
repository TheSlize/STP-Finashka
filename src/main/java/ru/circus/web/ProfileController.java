package ru.circus.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.circus.dto.ProfileForm;
import ru.circus.model.AppUser;
import ru.circus.service.UserService;

import java.security.Principal;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String show(Model model, Principal principal) {
        AppUser user = userService.findByUsername(principal.getName());
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setBirthDate(user.getBirthDate());
        form.setPhone(user.getPhone());
        form.setEmail(user.getEmail());
        model.addAttribute("form", form);
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result, Model model,
                       Principal principal, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("user", userService.findByUsername(principal.getName()));
            return "profile";
        }
        userService.updateProfile(principal.getName(), form);
        redirect.addFlashAttribute("message", "Личные данные сохранены");
        return "redirect:/profile";
    }
}
