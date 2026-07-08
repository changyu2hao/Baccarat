package com.example.baccarat.service;

import com.example.baccarat.entity.Game;
import com.example.baccarat.entity.User;
import com.example.baccarat.repository.GameRepository;
import com.example.baccarat.repository.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Random;

@Service
public class BaccaratService {
    private static final String[] SUITS = {"♠", "♥", "♦", "♣"};

    private final GameRepository gameRepository;
    private final UserRepository userRepository;
    private final MessageSource messageSource;
    private final Random random = new Random();

    public BaccaratService(GameRepository gameRepository, UserRepository userRepository,
                           MessageSource messageSource) {
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
        this.messageSource = messageSource;
    }

    @Transactional
    public Game playGame(User user, String betChoice, Double betAmount) {
        if (betAmount <= 0) {
            throw new IllegalArgumentException(msg("error.bet.amount.invalid"));
        }
        if (user.getBalance() < betAmount) {
            throw new IllegalArgumentException(msg("error.insufficient.balance",
                    String.format("%.1f", user.getBalance())));
        }

        PlayingCard[] playerCards = dealCards(2);
        PlayingCard[] bankerCards = dealCards(2);

        int playerPoints = calculatePoints(playerCards);
        int bankerPoints = calculatePoints(bankerCards);

        PlayingCard playerThirdCard = null;
        PlayingCard bankerThirdCard = null;

        if (playerPoints < 8 && bankerPoints < 8) {
            if (playerPoints <= 5) {
                playerThirdCard = dealOneCard();
                playerPoints = calculatePoints(appendCard(playerCards, playerThirdCard));
            }

            if (playerThirdCard == null) {
                if (bankerPoints <= 5) {
                    bankerThirdCard = dealOneCard();
                    bankerPoints = calculatePoints(appendCard(bankerCards, bankerThirdCard));
                }
            } else {
                bankerThirdCard = determineBankerThirdCard(bankerPoints, playerThirdCard.value);
                if (bankerThirdCard != null) {
                    bankerPoints = calculatePoints(appendCard(bankerCards, bankerThirdCard));
                }
            }
        }

        String playerCardsStr = formatCards(playerCards, playerThirdCard);
        String bankerCardsStr = formatCards(bankerCards, bankerThirdCard);

        String result;
        if (playerPoints > bankerPoints) {
            result = "PLAYER_WIN";
        } else if (bankerPoints > playerPoints) {
            result = "BANKER_WIN";
        } else {
            result = "TIE";
        }

        Double winAmount = calculateWinAmount(betChoice, result, betAmount);

        user.setBalance(user.getBalance() - betAmount);
        if (winAmount > 0) {
            user.setBalance(user.getBalance() + betAmount + winAmount);
        } else if (winAmount == 0) {
            user.setBalance(user.getBalance() + betAmount);
        }
        userRepository.save(user);

        Game game = new Game(user, betChoice, betAmount, playerCardsStr, bankerCardsStr,
                result, winAmount, playerPoints, bankerPoints);
        return gameRepository.save(game);
    }

    public List<Game> getRecentGames(User user) {
        return gameRepository.findTop10ByUserOrderByCreatedAtDesc(user);
    }

    private PlayingCard[] dealCards(int count) {
        PlayingCard[] cards = new PlayingCard[count];
        for (int i = 0; i < count; i++) {
            cards[i] = dealOneCard();
        }
        return cards;
    }

    private PlayingCard dealOneCard() {
        int value = random.nextInt(13) + 1;
        int suit = random.nextInt(4);
        return new PlayingCard(value, suit);
    }

    private int calculatePoints(PlayingCard[] cards) {
        int sum = 0;
        for (PlayingCard card : cards) {
            if (card.value >= 10) {
                sum += 0;
            } else {
                sum += card.value;
            }
        }
        return sum % 10;
    }

    private PlayingCard[] appendCard(PlayingCard[] base, PlayingCard extra) {
        PlayingCard[] all = new PlayingCard[base.length + 1];
        System.arraycopy(base, 0, all, 0, base.length);
        all[base.length] = extra;
        return all;
    }

    private String formatCards(PlayingCard[] baseCards, PlayingCard thirdCard) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < baseCards.length; i++) {
            sb.append(cardToDisplay(baseCards[i]));
            if (i < baseCards.length - 1) {
                sb.append(", ");
            }
        }
        if (thirdCard != null) {
            sb.append(", ").append(cardToDisplay(thirdCard));
        }
        return sb.toString();
    }

    private PlayingCard determineBankerThirdCard(int bankerPoints, int playerThirdCardValue) {
        return switch (bankerPoints) {
            case 0, 1, 2 -> dealOneCard();
            case 3 -> playerThirdCardValue == 8 ? null : dealOneCard();
            case 4 -> (playerThirdCardValue >= 2 && playerThirdCardValue <= 7) ? dealOneCard() : null;
            case 5 -> (playerThirdCardValue >= 4 && playerThirdCardValue <= 7) ? dealOneCard() : null;
            case 6 -> (playerThirdCardValue == 6 || playerThirdCardValue == 7) ? dealOneCard() : null;
            default -> null;
        };
    }

    private String cardToDisplay(PlayingCard card) {
        String rank = switch (card.value) {
            case 1 -> "A";
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            default -> String.valueOf(card.value);
        };
        return rank + SUITS[card.suit];
    }

    private Double calculateWinAmount(String betChoice, String result, Double betAmount) {
        if ("TIE".equals(result)) {
            if ("TIE".equals(betChoice)) {
                return betAmount * 8;
            }
            return 0.0;
        }
        if ("PLAYER_WIN".equals(result)) {
            if ("PLAYER".equals(betChoice)) {
                return betAmount;
            }
            return -betAmount;
        }
        if ("BANKER_WIN".equals(result)) {
            if ("BANKER".equals(betChoice)) {
                return betAmount * 0.95;
            }
            return -betAmount;
        }
        return 0.0;
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }

    private static class PlayingCard {
        final int value;
        final int suit;

        PlayingCard(int value, int suit) {
            this.value = value;
            this.suit = suit;
        }
    }
}
