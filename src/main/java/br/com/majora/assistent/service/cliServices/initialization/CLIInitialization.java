package br.com.majora.assistent.service.cliServices.initialization;

import br.com.majora.assistent.service.dependency.DependencyChecker;
import br.com.majora.assistent.service.installation.InstallationManager;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class CLIInitialization {
    private final CLIInitializationInput input;
    private final CLIInitializationDisplay display;
    private final DependencyRegistry dependencyRegistry;
    private final DependencyChecker dependencyChecker;
    private final InstallationManager installationManager;

    private volatile int selectedIndex = 0;

    private final ExecutorService dependencyExecutor = Executors.newSingleThreadExecutor();
    private final ScheduledExecutorService refreshExecutor = Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService installationExecutor = Executors.newSingleThreadExecutor();

    private final AtomicBoolean installationRunning = new AtomicBoolean(false);

    public CLIInitialization(CLIInitializationInput input, CLIInitializationDisplay display, DependencyRegistry dependencyRegistry, DependencyChecker dependencyChecker, InstallationManager installationManager) {
        this.input = input;
        this.display = display;
        this.dependencyRegistry = dependencyRegistry;
        this.dependencyChecker = dependencyChecker;
        this.installationManager = installationManager;
    }

    public boolean start() {
        boolean running = true;
        boolean startupAccepted = false;

        input.start();

        try {
            CompletableFuture<Void> checkTask = CompletableFuture.runAsync(dependencyChecker::checkDependencies, dependencyExecutor);

            renderInitialization(checkTask.isDone());

            AtomicReference<ScheduledFuture<?>> refreshTask = new AtomicReference<>();

            refreshTask.set(refreshExecutor.scheduleAtFixedRate(
                    () -> renderInitialization(checkTask.isDone()), 500, 500, TimeUnit.MILLISECONDS)
            );


            while (running) {
                CLIInitializationAction action = input.readAction();

                if(action == null) {
                    continue;
                }

                switch (action) {
                    case MOVE_UP -> {
                        int optionCount = getOptionCount();

                        if(optionCount > 0) {
                            selectedIndex = (selectedIndex - 1 + optionCount) % optionCount;
                        }
                    }

                    case MOVE_DOWN -> {
                        int optionCount = getOptionCount();

                        if(optionCount > 0) {
                            selectedIndex = (selectedIndex + 1) % optionCount;
                        }
                    }

                    case SELECT -> {
                        List<DependencyInfo> missingDependencies = getMissingDependencies();

                        if(canContinue() && selectedIndex == missingDependencies.size()) {
                            startupAccepted = true;
                            running = false;
                        } else if(selectedIndex < missingDependencies.size()) {
                            DependencyInfo selectedDependency = missingDependencies.get(selectedIndex);

                            startInstallation(selectedDependency.getName());
                        }
                    }

                    case EXIT -> running = false;
                }

                if(running) {
                    renderInitialization(checkTask.isDone());
                }
            }
        } finally {
            refreshExecutor.shutdownNow();
            dependencyExecutor.shutdownNow();
            installationExecutor.shutdown();
            input.stop();

        }
            return startupAccepted;
    }

    private List<DependencyInfo> getMissingDependencies() {
        return dependencyRegistry.getDependencies()
                .stream()
                .filter(dependency ->
                        dependency.getStatus() == DependencyStatus.NOT_INSTALLED
                                || dependency.getStatus() == DependencyStatus.INSTALLING
                                || dependency.getStatus() == DependencyStatus.ERROR)
                .toList();
    }

    private boolean canContinue() {
        return dependencyRegistry.getDependencies()
                .stream()
                .filter(DependencyInfo::isRequired)
                .allMatch(dependency ->
                        dependency.getStatus() == DependencyStatus.INSTALLED
                );
    }

    private void renderInitialization(boolean verificationFinished) {
        List<DependencyInfo> missingDependencies = verificationFinished
                ? getMissingDependencies()
                : List.of();

        boolean ready = verificationFinished && canContinue();

        int optionCount = missingDependencies.size() + (ready ? 1 : 0);

        if (optionCount > 0) {
            selectedIndex = Math.min(selectedIndex, optionCount - 1);
        } else {
            selectedIndex = 0;
        }

        display.render(missingDependencies, ready, selectedIndex);
    }

    private int getOptionCount() {
        int missingCount = getMissingDependencies().size();
        int continueCount = canContinue() ? 1 : 0;

        return missingCount + continueCount;
    }

    private void executeInstallation(String dependencyName) {
        try{
            installationManager.install(dependencyName);

            dependencyRegistry.updateProgress(dependencyName, 100);
            dependencyRegistry.updateStatus(dependencyName, DependencyStatus.INSTALLED);
        } catch(Exception e) {
            dependencyRegistry.updateStatus(dependencyName, DependencyStatus.ERROR);

            e.printStackTrace();
        } finally {
            installationRunning.set(false);
        }
    }

    private void startInstallation(String dependencyName) {
        if (!installationRunning.compareAndSet(false, true)) {
            return;
        }

        dependencyRegistry.updateProgress(dependencyName, 0);
        dependencyRegistry.updateStatus(
                dependencyName, DependencyStatus.INSTALLING
        );

        try {
            boolean interactive = installationManager
                    .requiresTerminalInteraction(dependencyName);

            if (interactive) {
                input.stop();

                try {
                    display.suspend();
                    executeInstallation(dependencyName);

                } finally {
                    display.resume();
                    input.start();
                }

            } else {
                installationExecutor.execute(
                        () -> executeInstallation(dependencyName)
                );
            }

        } catch (Exception e) {
            dependencyRegistry.updateStatus(
                    dependencyName, DependencyStatus.ERROR
            );

            installationRunning.set(false);
            e.printStackTrace();
        }
    }
}
