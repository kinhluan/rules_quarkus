package io.quarkus.bazel.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.quarkus.bootstrap.model.ApplicationModel;
import io.quarkus.bootstrap.model.ApplicationModelBuilder;
import io.quarkus.bootstrap.model.ExtensionCapabilities;
import io.quarkus.maven.dependency.ResolvedDependencyBuilder;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Capabilities declared by an extension must reach the ApplicationModel. Build steps check them:
 * without them SmallRye OpenAPI finds no REST endpoint and Hibernate Validator skips REST parameters.
 */
public class ExtensionCapabilitiesTest {

    @TempDir
    Path tmp;

    @Test
    public void capabilitiesFromTheDescriptorReachTheModel() throws Exception {
        Path jar = extensionJar("quarkus-rest-jackson-1.0.jar",
            "provides-capabilities=io.quarkus.rest.jackson,io.quarkus.resteasy.reactive.json.jackson\n"
                + "requires-capabilities=io.quarkus.rest\n");

        ExtensionInfo ext = ExtensionDetector.detectExtension(jar);
        assertNotNull(ext);

        ApplicationModel model = modelWith(List.of(ext));

        assertEquals(1, model.getExtensionCapabilities().size());
        ExtensionCapabilities caps = model.getExtensionCapabilities().iterator().next();
        assertEquals(List.of("io.quarkus.rest.jackson", "io.quarkus.resteasy.reactive.json.jackson"),
            List.copyOf(caps.getProvidesCapabilities()));
        assertEquals(List.of("io.quarkus.rest"), List.copyOf(caps.getRequiresCapabilities()));
    }

    @Test
    public void extensionWithoutCapabilitiesAddsNone() throws Exception {
        Path jar = extensionJar("quarkus-plain-1.0.jar", "deployment-artifact=io.quarkus\\:quarkus-plain-deployment\\:1.0\n");

        ApplicationModel model = modelWith(List.of(ExtensionDetector.detectExtension(jar)));

        assertEquals(0, model.getExtensionCapabilities().size());
    }

    private static ApplicationModel modelWith(List<ExtensionInfo> extensions) {
        ApplicationModelBuilder builder = new ApplicationModelBuilder();
        builder.setAppArtifact(ResolvedDependencyBuilder.newInstance()
            .setGroupId("io.quarkus.bazel").setArtifactId("app").setVersion("1.0.0-SNAPSHOT").setType("jar"));
        ApplicationModelFactory.registerCapabilities(builder, extensions);
        return builder.build();
    }

    private Path extensionJar(String name, String properties) throws Exception {
        Path jar = tmp.resolve(name);
        try (OutputStream out = Files.newOutputStream(jar); JarOutputStream jos = new JarOutputStream(out)) {
            jos.putNextEntry(new JarEntry("META-INF/quarkus-extension.properties"));
            jos.write(properties.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            jos.closeEntry();
        }
        return jar;
    }
}
