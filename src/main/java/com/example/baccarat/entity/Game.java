package com.example.baccarat.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String betChoice;

    @Column(nullable = false)
    private Double betAmount;

    @Column(nullable = false)
    private String playerCards;

    @Column(nullable = false)
    private String bankerCards;

    @Column(nullable = false)
    private Integer playerScore;

    @Column(nullable = false)
    private Integer bankerScore;

    @Column(nullable = false)
    private String result;

    @Column(nullable = false)
    private Double winAmount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Game() {}

    public Game(User user, String betChoice, Double betAmount, String playerCards,
                String bankerCards, String result, Double winAmount,
                Integer playerScore, Integer bankerScore) {
        this.user = user;
        this.betChoice = betChoice;
        this.betAmount = betAmount;
        this.playerCards = playerCards;
        this.bankerCards = bankerCards;
        this.result = result;
        this.winAmount = winAmount;
        this.createdAt = LocalDateTime.now();
        this.playerScore = playerScore;
        this.bankerScore = bankerScore;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getBetChoice() { return betChoice; }
    public void setBetChoice(String betChoice) { this.betChoice = betChoice; }

    public Double getBetAmount() { return betAmount; }
    public void setBetAmount(Double betAmount) { this.betAmount = betAmount; }

    public String getPlayerCards() { return playerCards; }
    public void setPlayerCards(String playerCards) { this.playerCards = playerCards; }

    public String getBankerCards() { return bankerCards; }
    public void setBankerCards(String bankerCards) { this.bankerCards = bankerCards; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public Double getWinAmount() { return winAmount; }
    public void setWinAmount(Double winAmount) { this.winAmount = winAmount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getPlayerScore() { return playerScore; }
    public void setPlayerScore(Integer playerScore) { this.playerScore = playerScore; }

    public Integer getBankerScore() { return bankerScore; }
    public void setBankerScore(Integer bankerScore) { this.bankerScore = bankerScore; }
}
