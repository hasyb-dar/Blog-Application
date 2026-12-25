package org.example.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorTitle", "403 - Forbidden");

        return "error";
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleConstraintException(ConstraintViolationException ex, Model model){
//        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorTitle", "400 - Invalid input");//valid
        return "error";
    }

    @ExceptionHandler(ResponseStatusException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResponseException(ResponseStatusException ex, Model model) {
        model.addAttribute("errorTitle", "404 - Resource not found"); //url based error
        return "error";
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMissingParameter(
            MissingServletRequestParameterException ex, Model model) {

        model.addAttribute("errorTitle", "400 - Missing Parameter");
//        model.addAttribute("errorMessage",
//                "Missing parameter: " + ex.getParameterName());

        return "error";
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, Model model) {

        model.addAttribute("errorTitle", "400 - Invalid Parameter");
        model.addAttribute("errorMessage",
                "Invalid value for: " + ex.getName());

        return "error";
    }
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneralException(Exception ex, Model model) {

        model.addAttribute("errorTitle", "500 - Internal Server Error");
        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }
}
