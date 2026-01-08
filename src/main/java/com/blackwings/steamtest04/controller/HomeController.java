package com.blackwings.steamtest04.controller;

import com.blackwings.steamtest04.dto.GameDTO;
import com.blackwings.steamtest04.entity.Category;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.service.CategoryService;
import com.blackwings.steamtest04.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private GameService gameService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/index")
    public String index() {
        return "index";
    }

    @GetMapping("/get_random_game")
    @ResponseBody
    public List<Game> getRandomGame() {
        return gameService.findRandom();
    }

    @GetMapping("/get_game_by_name")
    @ResponseBody
    public GameDTO getGameByName(String gameName) {
        return gameService.findGameByName(gameName);
    }

    // 新增：根据ID获取游戏详情
    @GetMapping("/get_game_by_id")
    @ResponseBody
    public GameDTO getGameById(@RequestParam Integer id) {
        return gameService.findGameById(id);
    }

    // 新增：搜索游戏
    @GetMapping("/search_games")
    @ResponseBody
    public List<Game> searchGames(@RequestParam String keyword) {
        return gameService.searchGames(keyword);
    }

    // 新增：获取搜索建议
    @GetMapping("/api/search_suggestions")
    @ResponseBody
    public List<Game> getSuggestions(@RequestParam String keyword) {
        return gameService.getSuggestions(keyword);
    }

    // 新增：游戏详情页面
    @GetMapping("/game/{id}")
    public String gameDetail(@PathVariable Integer id, Model model) {
        GameDTO game = gameService.findGameById(id);
        model.addAttribute("game", game);
        return "show_game";
    }
}