package edu.omarchevski.filip.container;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.model.Image;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public abstract class ContainerService {

    @Value("${docker.image.pull-timeout-seconds}")
    private Integer imagePullTimeoutSeconds;

    protected final DockerClient dockerClient;

    protected ContainerService(DockerClient dockerClient) {
        this.dockerClient = dockerClient;
    }

    public abstract void run(String code);

    /**
     * TODO image + tag format
     *
     */
    protected void pullImage(String image) {
        try {
            List<Image> images = dockerClient.listImagesCmd()
                    .withReferenceFilter(image)
                    .exec();
            if (images.isEmpty()) {
                boolean imagePullStatus = dockerClient.pullImageCmd(image)
                        .start()
                        .awaitCompletion(imagePullTimeoutSeconds, TimeUnit.SECONDS);
                if (!imagePullStatus) {
                    throw new IllegalStateException("Failed to pull image %s".formatted(image));
                }
            }
        } catch (InterruptedException exception) {
            log.error("Interrupted exception occurred while pulling image {}", image, exception);
            throw new IllegalStateException(exception);
        }
    }
}
