package com.example.baccarat.repository;

import com.example.baccarat.entity.Game;
import com.example.baccarat.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
    List<Game> findTop10ByUserOrderByCreatedAtDesc(User user);
}
