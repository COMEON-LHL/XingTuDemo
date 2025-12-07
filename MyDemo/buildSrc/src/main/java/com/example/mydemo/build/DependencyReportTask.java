package com.example.mydemo.build;

import org.gradle.api.DefaultTask;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Task that dumps当前 module 的依赖树，方便交付报告引用。
 */
public abstract class DependencyReportTask extends DefaultTask {

    @OutputFile
    public abstract RegularFileProperty getOutputFile();

    @Input
    public abstract Property<String> getVariantName();

    public DependencyReportTask() {
        getOutputs().upToDateWhen(task -> false);
    }

    @TaskAction
    public void generateReport() throws IOException {
        File file = getOutputFile().get().getAsFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (FileWriter writer = new FileWriter(file, true)) {
            writer.write("=== Dependency Report (" + getVariantName().get() + ") ===\n");
            writer.write("Generated at: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()) + "\n\n");
            for (Configuration configuration : getProject().getConfigurations()) {
                if (!configuration.isCanBeResolved()) {
                    continue;
                }
                writer.write("[" + configuration.getName() + "]\n");
                for (Dependency dependency : configuration.getDependencies()) {
                    writer.write(" - " + dependency.getGroup() + ":" + dependency.getName() + ":" + dependency.getVersion() + "\n");
                }
                writer.write("\n");
            }
            writer.write("==== End ====\n\n");
        }
        getLogger().lifecycle("Dependency report generated at {}", file.getAbsolutePath());
    }
}
