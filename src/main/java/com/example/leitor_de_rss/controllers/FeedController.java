package com.example.leitor_de_rss.controllers;

import com.apptasticsoftware.rssreader.Item;
import com.apptasticsoftware.rssreader.RssReader;
import com.example.leitor_de_rss.dtos.FeedDto;
import com.example.leitor_de_rss.dtos.FeedItemsDto;
import com.example.leitor_de_rss.models.Feed;
import com.example.leitor_de_rss.repositories.FeedRepository;
import jakarta.validation.Valid;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
@RequestMapping("")
public class FeedController {

    @Autowired
    private FeedRepository repository;

    @GetMapping
    public String index(Model model) {
       var feeds = repository.findAll();

       model.addAttribute("feeds", feeds);
       return "index";
    }

    @PostMapping
    public String create(@ModelAttribute @Valid FeedDto body, BindingResult result, RedirectAttributes attr){
        if (result.hasErrors()) {
            attr.addFlashAttribute("error", "Erro ao criar um novo feed;" );
        }

        var feed = new Feed();
        feed.setUrl(body.url());
        feed.setCategory(body.category());
        repository.save(feed);
        return "redirect:/";
    }

    @GetMapping("/show/{id}")
    public String show(@PathVariable Long id, Model model, RedirectAttributes attr) {
        var feed = repository.findById(id);
        if(feed.isPresent()) {

            var postFeed = feed.get();
            var rssReader = new RssReader();
            try {
                List<Item> posts = rssReader.read(postFeed.getUrl()).toList();
                var feedItems = posts.stream().map(item -> 
                    new FeedItemsDto(item.getTitle().orElse("null"),
                        item.getLink().orElse("null"),
                        item.getPubDate().orElse("null"),
                        item.getDescription().orElse("null"))
                );

                model.addAttribute("posts", feedItems);
                return "show";
            } catch (IOException e) {
                attr.addFlashAttribute("error", e.getMessage());
                return "redirect:/";
            }
        }
        attr.addFlashAttribute("error", "feed não encontrado");
        return "redirect:/";        
    }
    

    @DeleteMapping("/{id}")
    @ResponseBody
    public String destroy(@PathVariable Long id) {
        repository.deleteById(id);
        return "";
    }
}
