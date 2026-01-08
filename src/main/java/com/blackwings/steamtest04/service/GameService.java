package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.dto.GameDTO;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.mapper.GameMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService {
    @Autowired
    GameMapper gameMapper;

    public List<Game> findRandom() {
        return gameMapper.findRandom();
    }

    public GameDTO findGameByName(String gameName) {
        if (gameName == null) {
            throw new IllegalArgumentException("请输入游戏名称");
        }

        GameDTO game = gameMapper.findGameAllByName(gameName);
        if (game == null) {
            throw new RuntimeException("未找到名称为 " + gameName + " 的游戏");
        }

        return game;
    }

    public List<Game> selectGamesByProductId(Integer productId) {
        return gameMapper.selectGamesByProductId(productId);
    }

    public List<Game> selectGamesByCategoryId(Integer categoryId) {
        return gameMapper.selectGamesByCategoryId(categoryId);
    }

    // 新增：根据ID查找游戏
    public GameDTO findGameById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("游戏ID不能为空");
        }

        GameDTO game = gameMapper.findGameAllById(id);
        if (game == null) {
            throw new RuntimeException("未找到ID为 " + id + " 的游戏");
        }

        return game;
    }

    // 新增：搜索游戏
    public List<Game> searchGames(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return gameMapper.findRandom(); // 如果关键词为空，返回随机游戏
        }
        return gameMapper.searchGames("%" + keyword + "%");
    }

    // 新增：获取搜索建议
    public List<Game> getSuggestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return gameMapper.findRandom(); // 如果关键词为空，返回随机游戏
        }
        return gameMapper.getSuggestions("%" + keyword + "%");
    }
}