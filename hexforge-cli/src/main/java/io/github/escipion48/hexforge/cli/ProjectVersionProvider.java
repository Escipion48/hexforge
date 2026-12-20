package io.github.escipion48.hexforge.cli;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;
import picocli.CommandLine.IVersionProvider;

/** Reads the version Maven writes into {@code hexforge.properties} at build time. */
final class ProjectVersionProvider implements IVersionProvider {

    private static final String RESOURCE = "/hexforge.properties";

    @Override
    public String[] getVersion() {
        return new String[] {"hexforge " + load().getProperty("version")};
    }

    private static Properties load() {
        try (InputStream input = ProjectVersionProvider.class.getResourceAsStream(RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException(RESOURCE + " is missing from the classpath");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
