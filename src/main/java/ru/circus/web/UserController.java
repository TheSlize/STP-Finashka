package ru.circus.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.circus.model.AppUser;
import ru.circus.model.Role;
import ru.circus.service.UserCriteria;
import ru.circus.service.UserService;

import java.security.Principal;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") UserCriteria criteria, Model model, Principal principal) {
        model.addAttribute("items", userService.search(criteria));
        model.addAttribute("roles", Role.values());
        model.addAttribute("currentUsername", principal.getName());
        return "users";
    }

    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable("id") Long id, @RequestParam("role") Role role,
                             @RequestParam(name = "returnUrl", required = false) String returnUrl,
                             Principal principal, RedirectAttributes redirect) {
        AppUser user = userService.changeRole(id, role, principal.getName());
        redirect.addFlashAttribute("message",
                "Роль пользователя " + user.getUsername() + ": " + role.getLabel());
        return Redirects.back(returnUrl, "/users");
    }
}
