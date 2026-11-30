package course;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import lombok.Getter;
import lombok.Setter;

@RestController
@RequestMapping("/api")
class CourseController {
    private final UserServiceImpl users;
    private final JwtUtils jwt;
    private final ActivityImages images;

    CourseController(UserServiceImpl users, JwtUtils jwt, ActivityImages images) {
        this.users = users;
        this.jwt = jwt;
        this.images = images;
    }

    @PostMapping(path = "/user/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Result<String>> login(@RequestBody Credentials credentials) {
        UserDto user = users.authenticate(credentials.getName(), credentials.getPassword());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Result.fail("用户名或密码错误"));
        }
        return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(Result.ok(jwt.createToken(user)));
    }

    @PostMapping(path = "/user/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Result<Void>> register(@RequestBody Credentials credentials) {
        try {
            if (!users.register(credentials.getName(), credentials.getPassword())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Result.fail("用户名已被使用"));
            }
        } catch (IllegalArgumentException invalidCredentials) {
            return ResponseEntity.badRequest().body(Result.fail(invalidCredentials.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Result.ok(null));
    }

    @PostMapping(path = "/activity/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<Result<String>> upload(
            @RequestAttribute(SecurityFilter.CURRENT_USER) Long userId,
            @RequestParam(name = "file", required = false) MultipartFile file) throws IOException {
        if (file == null || !images.isJpeg(file)) {
            return ResponseEntity.badRequest().body(Result.fail("请选择有效的 JPG 图片（最多 2400 万像素）"));
        }
        return ResponseEntity.ok(Result.ok(images.save(userId, file)));
    }

    @Getter
    @Setter
    static class Credentials {
        private String name;
        private String password;
    }
}
