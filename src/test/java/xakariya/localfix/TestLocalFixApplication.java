package xakariya.localfix;

import org.springframework.boot.SpringApplication;

public class TestLocalFixApplication {

    public static void main(String[] args) {
        SpringApplication.from(LocalFixApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
