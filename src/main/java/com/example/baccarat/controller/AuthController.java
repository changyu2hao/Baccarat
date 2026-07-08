package com.example.baccarat.controller;

import com.example.baccarat.config.LoginInterceptor;
import com.example.baccarat.entity.User;
import com.example.baccarat.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final AuthService authService;
    private final MessageSource messageSource;

    public AuthController(AuthService authService, MessageSource messageSource) {
        this.authService = authService;
        this.messageSource = messageSource;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(LoginInterceptor.SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        model.addAttribute("initialBalance", User.INITIAL_BALANCE);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        try {
            User user = authService.login(username, password);
            session.setAttribute(LoginInterceptor.SESSION_USER_ID, user.getId());
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("initialBalance", User.INITIAL_BALANCE);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(LoginInterceptor.SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        model.addAttribute("initialBalance", User.INITIAL_BALANCE);
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           HttpSession session,
                           Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", msg("error.password.mismatch"));
            model.addAttribute("initialBalance", User.INITIAL_BALANCE);
            return "register";
        }
        try {
            User user = authService.register(username, password);
            session.setAttribute(LoginInterceptor.SESSION_USER_ID, user.getId());
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("initialBalance", User.INITIAL_BALANCE);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }
}
