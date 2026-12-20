package com.example.app.notes.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.notes.application.port.in.query.GetMyNotesQuery;
import com.example.app.notes.domain.NoteSummary;

import java.util.List;

/** Executes {@link GetMyNotesQuery}. */
public interface GetMyNotesUseCase extends UseCase<GetMyNotesQuery, List<NoteSummary>> {}
