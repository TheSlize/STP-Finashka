package ru.circus.web;

import jakarta.servlet.http.HttpServletRequest;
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
import ru.circus.dto.PerformanceForm;
import ru.circus.model.AppUser;
import ru.circus.model.Booking;
import ru.circus.service.ActService;
import ru.circus.service.BookingService;
import ru.circus.service.OperationException;
import ru.circus.service.PerformanceCriteria;
import ru.circus.service.PerformanceService;
import ru.circus.service.UserService;

@Controller
@RequestMapping("/performances")
public class PerformanceController {

    private final PerformanceService performanceService;
    private final ActService actService;
    private final BookingService bookingService;
    private final UserService userService;

    public PerformanceController(PerformanceService performanceService, ActService actService,
                                 BookingService bookingService, UserService userService) {
        this.performanceService = performanceService;
        this.actService = actService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") PerformanceCriteria criteria, Model model,
                       HttpServletRequest request) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new PerformanceForm());
        }
        model.addAttribute("items", performanceService.search(criteria));
        if (request.isUserInRole("MANAGER")) {
            model.addAttribute("acts", actService.findAll());
        }
        if (request.isUserInRole("CASHIER")) {
            model.addAttribute("visitors", userService.findVisitors());
        }
        return "performances";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PerformanceForm form, BindingResult result,
                         @RequestParam(name = "returnUrl", required = false) String returnUrl, RedirectAttributes redirect) {
        form.setId(null);
        save(form, result, redirect);
        return Redirects.back(returnUrl, "/performances");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("form") PerformanceForm form,
                         BindingResult result, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                         RedirectAttributes redirect) {
        form.setId(id);
        save(form, result, redirect);
        return Redirects.back(returnUrl, "/performances");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                         RedirectAttributes redirect) {
        performanceService.delete(id);
        redirect.addFlashAttribute("message", "Представление удалено");
        return Redirects.back(returnUrl, "/performances");
    }

    @PostMapping("/{id}/book")
    public String book(@PathVariable("id") Long id, @RequestParam(name = "seats", defaultValue = "0") int seats,
                       @RequestParam(name = "visitorId", required = false) Long visitorId,
                       HttpServletRequest request, RedirectAttributes redirect) {
        AppUser visitor;
        if (!request.isUserInRole("CASHIER")) {
            visitor = userService.findByUsername(request.getRemoteUser());
        } else if (visitorId != null) {
            visitor = userService.findVisitor(visitorId);
        } else {
            throw new OperationException("Выберите зрителя, на которого оформляется бронь.");
        }
        Booking booking = bookingService.book(id, visitor, seats);
        redirect.addFlashAttribute("message", "Бронь № " + booking.getId() + " оформлена");
        return "redirect:/bookings";
    }

    private void save(PerformanceForm form, BindingResult result, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                performanceService.save(form);
                redirect.addFlashAttribute("message", "Представление сохранено: " + form.getTitle());
                return;
            } catch (OperationException e) {
                result.reject("operation", e.getMessage());
            }
        }
        Redirects.reopen("performance-dialog", result, redirect);
    }
}
