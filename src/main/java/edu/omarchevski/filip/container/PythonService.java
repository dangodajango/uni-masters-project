package edu.omarchevski.filip.container;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.Volume;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PythonService extends ContainerService {

    private static final String PATH_TO_PYTHON_EXECUTABLE_IN_CONTAINER = "/app/script.py";

    private final String pythonBaseImage;

    private final String pathToPythonTemplate;

    protected PythonService(DockerClient dockerClient,
                            @Value("${docker.image.python.base}") String pythonBaseImage,
                            @Value("${docker.image.python.template}") String pathToPythonTemplate
    ) {
        super(dockerClient);
        this.pythonBaseImage = pythonBaseImage;
        this.pathToPythonTemplate = pathToPythonTemplate;
    }

    @Override
    public void run(String code) {
        try {
            pullImage(pythonBaseImage);
            // TODO update template with client code
            String containerId = executeContainer(pathToPythonTemplate);
            // TODO process logs
            extractResults(containerId);
        } catch (InterruptedException interruptedException) {
            // TODO add log once the run can be associated with an ID
            throw new IllegalStateException(interruptedException);
        }
    }

    /**
     *
     * @return todo
     */
    private String executeContainer(String pathToUpdatedTemplate) throws InterruptedException {
        CreateContainerResponse createContainerResponse = dockerClient.createContainerCmd(pythonBaseImage)
                .withBinds(new Bind(pathToUpdatedTemplate, new Volume(PATH_TO_PYTHON_EXECUTABLE_IN_CONTAINER)))
                .withCmd("python3", PATH_TO_PYTHON_EXECUTABLE_IN_CONTAINER)
                .exec();
        dockerClient.startContainerCmd(createContainerResponse.getId()).exec();
        dockerClient.waitContainerCmd(createContainerResponse.getId())
                .start()
                .awaitCompletion();
        return createContainerResponse.getId();
    }

    private void extractResults(String containerId) throws InterruptedException {
        dockerClient.logContainerCmd(containerId)
                .withStdOut(true)
                .withStdErr(true)
                .withFollowStream(true)
                .exec(new ResultCallback.Adapter<Frame>() {
                    @Override
                    public void onNext(Frame frame) {
                        System.out.println(new String(frame.getPayload()));
                    }
                })
                .awaitCompletion();
    }
}
