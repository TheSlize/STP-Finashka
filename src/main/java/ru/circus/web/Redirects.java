package ru.circus.web;

import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

final class Redirects {

    private Redirects() {
    }

    static String back(String returnUrl, String path) {
        return "redirect:" + (returnUrl != null && returnUrl.startsWith(path + "?") ? returnUrl : path);
    }

    static void reopen(String dialog, BindingResult result, RedirectAttributes redirect) {
        redirect.addFlashAttribute(result.getObjectName(), result.getTarget());
        redirect.addFlashAttribute(BindingResult.MODEL_KEY_PREFIX + result.getObjectName(), result);
        redirect.addFlashAttribute("openDialog", dialog);
    }
}
