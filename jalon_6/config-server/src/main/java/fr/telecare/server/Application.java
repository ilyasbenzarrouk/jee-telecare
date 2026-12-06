package fr.telecare.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;
import org.eclipse.jgit.api.Git;
import java.nio.file.*;

@SpringBootApplication
@EnableConfigServer
public class Application {
    public static void main(String[] args) throws Exception {
        Path repo = Path.of(System.getenv().getOrDefault("TELE_CONFIG_DIR", "config-repo")).toAbsolutePath();
        if (!Files.isDirectory(repo) && Files.isDirectory(Path.of("../config-repo"))) {
            repo = Path.of("../config-repo").toAbsolutePath();
        }
        if (!Files.exists(repo.resolve("application.properties"))) {
            throw new IllegalStateException("Ouvrir le jalon ou définir TELE_CONFIG_DIR : " + repo);
        }
        try (Git git = Git.init().setDirectory(repo.toFile()).setInitialBranch("main").call()) {
            git.add().addFilepattern(".").call();
            if (!git.status().call().isClean()) {
                git.commit().setAuthor("Tele-Care", "atelier@example.test")
                    .setCommitter("Tele-Care", "atelier@example.test").setMessage("Configuration du jalon").call();
            }
        }
        System.setProperty("spring.cloud.config.server.git.uri", repo.toUri().toString());
        SpringApplication.run(Application.class, args);
    }
}
