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
     * @param image string in the form {@code <image-name>[:<tag>]}
     */
    protected void pullImage(String image) throws InterruptedException {
        log.info("Checking if the image {} exists locally", image);
        List<Image> images = dockerClient.listImagesCmd()
                .withReferenceFilter(image)
                .exec();
        if (images.isEmpty()) {
            log.info("The image {} doesn't exist locally. Will try to pull it from the registry", image);
            boolean imagePullStatus = dockerClient.pullImageCmd(image)
                    .start()
                    .awaitCompletion(imagePullTimeoutSeconds, TimeUnit.SECONDS);
            if (!imagePullStatus) {
                log.error("The image {} was not pulled successfully", image);
                throw new IllegalStateException("Failed to pull image %s".formatted(image));
            }
        }
        log.info("The image {} exists locally, skipping the pull stage", image);
    }
}
