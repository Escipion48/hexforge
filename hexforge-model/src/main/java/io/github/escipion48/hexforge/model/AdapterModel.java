package io.github.escipion48.hexforge.model;

import java.util.Optional;

/** Something a kit builds: a primary adapter or a secondary port with a {@code kit}. */
public sealed interface AdapterModel permits PrimaryAdapterModel, SecondaryPortModel {

    String name();

    /** Id of the kit that builds it; a secondary port without kit generates only the port. */
    Optional<String> kitId();

    SourceLocation at();
}
