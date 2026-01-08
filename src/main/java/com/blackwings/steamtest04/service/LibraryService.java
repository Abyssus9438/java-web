package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.dto.LibraryDTO;
import com.blackwings.steamtest04.entity.Library;
import com.blackwings.steamtest04.mapper.LibraryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LibraryService {
    @Autowired
    LibraryMapper libraryMapper;

    public void addLibrary(LibraryDTO libraryDTO) {
        System.out.println(libraryDTO);
        libraryMapper.addLibrary(libraryDTO);
    }

    public boolean checkGameOwnership(Integer userId, Integer gameId) {
        Integer count = libraryMapper.checkGameOwnership(userId, gameId);
        return count != null && count > 0;
    }

    public java.util.List<Library> getUserLibrary(Integer userId) {
        return libraryMapper.getUserLibrary(userId);
    }
}
