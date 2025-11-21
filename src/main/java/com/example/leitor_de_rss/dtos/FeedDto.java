package com.example.leitor_de_rss.dtos;

import jakarta.validation.constraints.NotBlank;

public record FeedDto(@NotBlank String url,@NotBlank String category) { }