package br.com.liol.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigLoader {

    private ConfigLoader() {}

    public static Properties carregar(String caminho) {
        if (caminho == null || caminho.isBlank()) {
            throw new IllegalArgumentException("O caminho do arquivo de configuração não pode ser vazio.");
        }

        String normalizado = caminho.startsWith("/") ? caminho.substring(1) : caminho;
        Properties props = new Properties();

        try (InputStream in = abrirStream(normalizado)) {
            if (in == null) {
                throw new IllegalStateException(
                    "Arquivo de configuração '" + normalizado + "' não encontrado. " +
                    "Crie-o a partir do arquivo .example correspondente em src/main/resources/config/."
                );
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo de configuração: " + normalizado, e);
        }
    }

    private static InputStream abrirStream(String normalizado) throws IOException {
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) {
            InputStream stream = contextLoader.getResourceAsStream(normalizado);
            if (stream != null) {
                return stream;
            }
        }

        InputStream classStream = ConfigLoader.class.getResourceAsStream("/" + normalizado);
        if (classStream != null) {
            return classStream;
        }

        Path localPath = Path.of("src", "main", "resources", normalizado);
        if (Files.exists(localPath)) {
            return new FileInputStream(localPath.toFile());
        }

        Path directPath = Path.of(normalizado);
        if (Files.exists(directPath)) {
            return new FileInputStream(directPath.toFile());
        }

        return null;
    }
}
