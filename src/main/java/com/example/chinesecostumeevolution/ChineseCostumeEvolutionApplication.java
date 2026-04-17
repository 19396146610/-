package com.example.chinesecostumeevolution;

import com.example.chinesecostumeevolution.util.ImageImportUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ChineseCostumeEvolutionApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChineseCostumeEvolutionApplication.class, args);
    }

    @Bean
    public CommandLineRunner importImages(ImageImportUtil imageImportUtil) {
        return args -> {
            // 在应用启动时导入图片
            imageImportUtil.importImages();
        };
    }

}
