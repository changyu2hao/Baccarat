package com.example.baccarat.controller;

import com.example.baccarat.config.LoginInterceptor;
import com.example.baccarat.entity.Game;
import com.example.baccarat.entity.User;
import com.example.baccarat.service.AuthService;
import com.example.baccarat.service.BaccaratService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class GameController {
    private final BaccaratService baccaratService;
    private final AuthService authService;

    public GameController(BaccaratService baccaratService, AuthService authService) {
        this.baccaratService = baccaratService;
        this.authService = authService;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        populateCommonModel(model, user, null, null);
        return "index";
    }

    @PostMapping("/play")
    public String play(@RequestParam String betChoice,
                       @RequestParam Double betAmount,
                       HttpSession session,
                       Model model) {
        User user = getCurrentUser(session);

        try {
            Game game = baccaratService.playGame(user, betChoice, betAmount);
            user = authService.getUserById(user.getId());

            String resultType;
            if (game.getWinAmount() > 0) {
                resultType = "win";
            } else if (game.getWinAmount() < 0) {
                resultType = "lose";
            } else {
                resultType = "tie";
            }

            populateCommonModel(model, user, game, resultType);
            model.addAttribute("lastBetAmount", betAmount);
            return "index";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            populateCommonModel(model, user, null, null);
            model.addAttribute("selectedBet", betChoice);
            return "index";
        }
    }

    private User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute(LoginInterceptor.SESSION_USER_ID);
        return authService.getUserById(userId);
    }

    private void populateCommonModel(Model model, User user, Game game, String resultType) {
        List<Game> recentGames = baccaratService.getRecentGames(user);
        model.addAttribute("user", user);
        model.addAttribute("recentGames", recentGames);
        if (game != null) {
            model.addAttribute("game", game);
            model.addAttribute("resultType", resultType);
        }
    }
}
