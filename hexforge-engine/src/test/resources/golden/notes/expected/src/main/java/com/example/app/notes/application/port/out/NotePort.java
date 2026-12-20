package com.example.app.notes.application.port.out;

import com.example.app.common.EntityPort;
import com.example.app.notes.domain.Note;

import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.List;
import java.util.UUID;

@SecondaryPort
public interface NotePort extends EntityPort<Note, UUID> {
    List<Note> findAllByOwnerId(UUID ownerId);
}
