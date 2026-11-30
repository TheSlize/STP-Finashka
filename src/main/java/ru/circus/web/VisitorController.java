package ru.circus.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.circus.dto.ProfileForm;
import ru.circus.dto.RegistrationForm;
import ru.circus.service.UserService;
import ru.circus.service.VisitorCriteria;

@Controller
@RequestMapping("/visitors")
public class VisitorController {

    private final UserService userService;
    private final RegistrationChecker registrationChecker;

    public VisitorController(UserService userService, RegistrationChecker registrationChecker) {
        this.userService = userService;
        this.registrationChecker = registrationChecker;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") VisitorCriteria criteria, Model model) {
        if (!model.containsAttribute("registration")) {
            model.addAttribute("registration", new RegistrationForm());
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ProfileForm());
        }
        model.addAttribute("items", userService.searchVisitors(criteria));
        return "visitors";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("registration") RegistrationForm form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        registrationChecker.check(form, result);
        if (result.hasErrors()) {
            Redirects.reopen("registration-dialog", result, redirect);
        } else {
            userService.register(form);
            redirect.addFlashAttribute("message", "Зритель зарегистрирован: " + form.getFullName());
        }
        return Redirects.back(returnUrl, "/visitors");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            Redirects.reopen("visitor-dialog", result, redirect);
            redirect.addFlashAttribute("visitorId", id);
        } else {
            userService.updateVisitor(id, form);
            redirect.addFlashAttribute("message", "Данные зрителя изменены: " + form.getFullName());
        }
        return Redirects.back(returnUrl, "/visitors");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                         RedirectAttributes redirect) {
        userService.deleteVisitor(id);
        redirect.addFlashAttribute("message", "Зритель удалён");
        return Redirects.back(returnUrl, "/visitors");
    }
}
