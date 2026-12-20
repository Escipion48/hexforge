package com.example.app.notes.application.service;

import com.example.app.notes.application.port.in.GetMyNotesUseCase;
import com.example.app.notes.application.port.in.query.GetMyNotesQuery;
import com.example.app.notes.domain.NoteSummary;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetMyNotesService implements GetMyNotesUseCase {
    @Override
    public List<NoteSummary> execute(GetMyNotesQuery input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
