package com.AI_investigator.service;

import com.AI_investigator.Repo.SSRRepo;
import com.AI_investigator.model.SSR;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SSRService {

    @Autowired
    private SSRRepo ssrRepo;

    public SSR getSSRList(int ssrID) {
        return ssrRepo.findById(Long.valueOf(ssrID)).orElse(null);
    }
}
