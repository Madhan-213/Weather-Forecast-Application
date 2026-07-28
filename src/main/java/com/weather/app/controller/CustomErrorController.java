package com.weather.app.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;

/**
 * Custom Error Controller overriding Spring Boot's default error page logic.
 */
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = 500;

        if (status != null) {
            try {
                statusCode = Integer.parseInt(status.toString());
            } catch (NumberFormatException ignored) {}
        }

        model.addAttribute("status", statusCode);
        model.addAttribute("timestamp", LocalDateTime.now());

        if (statusCode == HttpStatus.NOT_FOUND.value()) {
            model.addAttribute("error", "Page Not Found");
            model.addAttribute("message", "The page or city resource you requested could not be found.");
            return "error/404";
        } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
            model.addAttribute("error", "Internal Server Error");
            model.addAttribute("message", "An unexpected error occurred on the server. Please try again later.");
            return "error/500";
        }

        model.addAttribute("error", "Unexpected Error");
        model.addAttribute("message", "Something went wrong while processing your request.");
        return "error/error";
    }
}
