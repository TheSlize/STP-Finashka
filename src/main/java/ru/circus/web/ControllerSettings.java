package ru.circus.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.circus.service.NotFoundException;
import ru.circus.service.OperationException;

@ControllerAdvice
public class ControllerSettings {

    @InitBinder({"criteria", "form"})
    public void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(NotFoundException e, Model model) {
        model.addAttribute("reason", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(OperationException.class)
    public String operation(OperationException e, HttpServletRequest request, RedirectAttributes redirect) {
        return showError(e.getMessage(), request, redirect);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public String conflict(HttpServletRequest request, RedirectAttributes redirect) {
        return showError("Запись уже изменил другой пользователь. Обновите страницу и повторите действие.",
                request, redirect);
    }

    private static String showError(String text, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", text);
        String section = "/" + request.getServletPath().split("/")[1];
        return Redirects.back(request.getParameter("returnUrl"), section);
    }
}
