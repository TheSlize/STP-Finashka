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
import ru.circus.model.Artist;
import ru.circus.service.ArtistCriteria;
import ru.circus.service.ArtistService;

@Controller
@RequestMapping("/artists")
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") ArtistCriteria criteria, Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new Artist());
        }
        model.addAttribute("items", artistService.search(criteria));
        return "artists";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") Artist form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        form.setId(null);
        save(form, result, redirect);
        return Redirects.back(returnUrl, "/artists");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("form") Artist form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        form.setId(id);
        save(form, result, redirect);
        return Redirects.back(returnUrl, "/artists");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                         RedirectAttributes redirect) {
        artistService.delete(id);
        redirect.addFlashAttribute("message", "Артист удалён");
        return Redirects.back(returnUrl, "/artists");
    }

    private void save(Artist form, BindingResult result, RedirectAttributes redirect) {
        if (form.getBirthDate() != null && form.getHireDate() != null
                && !form.getHireDate().isAfter(form.getBirthDate())) {
            result.rejectValue("hireDate", "beforeBirth", "Дата приёма должна быть позже даты рождения");
        }
        if (result.hasErrors()) {
            Redirects.reopen("artist-dialog", result, redirect);
            return;
        }
        artistService.save(form);
        redirect.addFlashAttribute("message", "Артист сохранён: " + form.getFullName());
    }
}
