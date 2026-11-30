package ru.circus.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.circus.model.BookingStatus;
import ru.circus.service.BookingCriteria;
import ru.circus.service.BookingService;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public String list(@ModelAttribute("criteria") BookingCriteria criteria, Model model,
                       HttpServletRequest request) {
        model.addAttribute("items", bookingService.search(criteria, owner(request)));
        model.addAttribute("statuses", BookingStatus.values());
        return "bookings";
    }

    @PostMapping("/{id}/pay")
    public String pay(@PathVariable("id") Long id, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                      RedirectAttributes redirect) {
        bookingService.pay(id);
        redirect.addFlashAttribute("message", "Бронь № " + id + " оплачена");
        return Redirects.back(returnUrl, "/bookings");
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, @RequestParam(name = "returnUrl", required = false) String returnUrl,
                         HttpServletRequest request, RedirectAttributes redirect) {
        bookingService.cancel(id, owner(request));
        redirect.addFlashAttribute("message", "Бронь № " + id + " отменена");
        return Redirects.back(returnUrl, "/bookings");
    }

    private static String owner(HttpServletRequest request) {
        return request.isUserInRole("CASHIER") ? null : request.getRemoteUser();
    }
}
