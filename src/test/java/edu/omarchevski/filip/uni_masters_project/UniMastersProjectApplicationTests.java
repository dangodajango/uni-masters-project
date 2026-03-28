package edu.omarchevski.filip.uni_masters_project;

import edu.omarchevski.filip.ContainerServiceaaa;
import edu.omarchevski.filip.container.PythonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class UniMastersProjectApplicationTests {

    @Autowired
    private PythonService dockerClient;

	@Test
	void contextLoads() throws InterruptedException {
        // Given
       dockerClient.run("adwad");
	}

}
