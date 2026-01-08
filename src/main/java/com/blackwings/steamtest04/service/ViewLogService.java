package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.dto.ViewLogDTO;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.entity.ViewLog;
import com.blackwings.steamtest04.mapper.ViewLogMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ViewLogService {
    @Autowired
    ViewLogMapper viewLogMapper;

    public boolean insertLogView(ViewLogDTO viewLogDTO) {
        try {
            viewLogMapper.insertLogView(viewLogDTO);
            return true;
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }

    public List<ViewLog> selectLogView(Integer userId) {
         return viewLogMapper.selectLogView(userId);
    }

    public Game selectGameById(Integer id) {
        return viewLogMapper.selectGameById(id);
    }

    public void deleteLogById(Integer Id) {
        viewLogMapper.deleteLogById(Id);
    }

    public void deleteAllLog(Integer userId) {
        viewLogMapper.deleteLogByUserId(userId);
    }
}
