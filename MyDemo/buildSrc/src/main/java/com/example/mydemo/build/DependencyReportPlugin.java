package com.example.mydemo.build;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.tasks.TaskProvider;

import java.io.File;

/**
 * Registers一个自定义任务，在assemble之后输出依赖树到 build/reports。
 */
public class DependencyReportPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        project.afterEvaluate(proj -> {
            proj.getTasks().matching(task -> task.getName().startsWith("assemble"))
                    .all(task -> task.finalizedBy(registerReportTask(proj, task)));
        });
    }

    private Task registerReportTask(Project project, Task assembleTask) {
        String variantName = assembleTask.getName();
        TaskProvider<DependencyReportTask> provider = project.getTasks().register(
                "dependencyReport" + capitalize(variantName),
                DependencyReportTask.class,
                task -> {
                    File output = new File(project.getBuildDir(), "reports/dependency-report.txt");
                    task.getOutputFile().set(output);
                    task.getVariantName().set(variantName);
                }
        );
        return provider.get();
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
