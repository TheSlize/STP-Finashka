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
import ru.circus.dto.ActForm;
import ru.circus.service.ActCriteria;
import ru.circus.service.ActService;
import ru.circus.service.ArtistService;
import ru.circus.service.OperationException;

@Controller
@RequestMapping("/acts")
public class ActController {

    private final ActService actService;
    private final ArtistService artistService;

    public ActController(ActService actService, ArtistService artistService) {
        this.actService = actService;
        this.artistService = artistService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") ActCriteria criteria, Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ActForm());
        }
        model.addAttribute("items", actService.search(criteria));
        model.addAttribute("artists", artistService.findAll());
        return "acts";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ActForm form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        form.setId(null);
        save(form, result, redirect);
        return Redirects.back(returnUrl, "/acts");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("form") ActForm form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        form.setId(id);
        save(form, result, redirect);
        return Redirects.back(returnUrl, "/acts");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                         RedirectAttributes redirect) {
        actService.delete(id);
        redirect.addFlashAttribute("message", "Номер удалён");
        return Redirects.back(returnUrl, "/acts");
    }

    private void save(ActForm form, BindingResult result, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                actService.save(form);
                redirect.addFlashAttribute("message", "Номер сохранён: " + form.getTitle());
                return;
            } catch (OperationException e) {
                result.reject("operation", e.getMessage());
            }
        }
        Redirects.reopen("act-dialog", result, redirect);
    }
}
