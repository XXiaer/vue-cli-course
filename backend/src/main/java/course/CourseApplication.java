package course;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class CourseApplication {
    public static void main(String[] args) {
        SpringApplication.run(CourseApplication.class, args);
    }

    @Bean
    @Profile("dev")
    ApplicationRunner seedCourseUser(UserServiceImpl users,
            @Value("${course.seed-username}") String name, @Value("${course.seed-password}") String password,
            @Value("${course.admin-username}") String adminName, @Value("${course.admin-password}") String adminPassword) {
        return args -> {
            if (!password.isEmpty()) {
                users.createInitialUser(name, password);
            }
            if (!adminPassword.isEmpty()) {
                users.createInitialAdmin(adminName, adminPassword);
            }
        };
    }
}
