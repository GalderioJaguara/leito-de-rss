package com.example.leitor_de_rss.repositories;

import com.example.leitor_de_rss.models.Feed;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedRepository extends JpaRepository<Feed, Long> {
}
