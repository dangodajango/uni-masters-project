package edu.omarchevski.filip.configuration;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.okhttp.OkDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DockerConfiguration {

    @Bean
    public DockerClientConfig dockerClientConfig(@Value("${docker.host}") String dockerHost) {
        return DefaultDockerClientConfig.createDefaultConfigBuilder()
                .withDockerHost(dockerHost)
                .build();
    }

    /**
     * The Docker daemon may be exposed either using a TCP network protocol or, if it is running on the same host
     * as the service, it can be reached using an Inter Process Communication (IPC) solution - Unix Socket or Windows Pipe.
     * Because we need a solution to translate the HTTP request to the appropriate communication protocol, we need а transport.
     * For that, the OkHttp client is used.
     */
    @Bean
    public DockerHttpClient dockerHttpClient(DockerClientConfig config) {
        return new OkDockerHttpClient.Builder()
                .dockerHost(config.getDockerHost())
                .sslConfig(config.getSSLConfig())
                .build();
    }


    @Bean
    public DockerClient dockerClient(DockerClientConfig config, DockerHttpClient httpClient) {
        return DockerClientImpl.getInstance(config, httpClient);
    }
}
