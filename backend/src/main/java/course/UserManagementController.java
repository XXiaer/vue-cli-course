package course;

import java.util.Map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/user")
class UserManagementController {
    private final UserServiceImpl users;

    UserManagementController(UserServiceImpl users) {
        this.users = users;
    }

    @GetMapping("/list")
    Result<Map<String, Object>> list(
            @RequestAttribute(SecurityFilter.CURRENT_USER) Long caller,
            @RequestAttribute(SecurityFilter.CURRENT_ROLE) String callerRole,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String role) {
        boolean canManage = UserServiceImpl.ADMIN.equals(callerRole);
        IPage<UserListItem> result = users.listUsers(caller, canManage, page, pageSize, keyword, role);
        return Result.ok(Map.of("records", result.getRecords(), "total", result.getTotal(), "canManage", canManage));
    }

    @PostMapping("/add")
    ResponseEntity<Result<Void>> add(@RequestAttribute(SecurityFilter.CURRENT_ROLE) String callerRole,
            @RequestBody UserForm form) {
        requireAdmin(callerRole);
        if (!users.addManagedUser(form.username, form.password, form.name, form.phone, form.role, form.status)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Result.fail("该账号已存在，请更换"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Result.ok(null));
    }

    @PostMapping("/update")
    ResponseEntity<Result<Void>> update(@RequestAttribute(SecurityFilter.CURRENT_USER) Long caller,
            @RequestAttribute(SecurityFilter.CURRENT_ROLE) String callerRole, @RequestBody UserForm form) {
        requireAdmin(callerRole);
        return updated(users.editManagedUser(requireId(form.id), caller, form.name, form.phone, form.role, form.status));
    }

    @PostMapping("/status")
    ResponseEntity<Result<Void>> status(@RequestAttribute(SecurityFilter.CURRENT_USER) Long caller,
            @RequestAttribute(SecurityFilter.CURRENT_ROLE) String callerRole, @RequestBody UserForm form) {
        requireAdmin(callerRole);
        return updated(users.changeStatus(requireId(form.id), caller, form.status));
    }

    @PostMapping("/delete")
    ResponseEntity<Result<Void>> delete(@RequestAttribute(SecurityFilter.CURRENT_USER) Long caller,
            @RequestAttribute(SecurityFilter.CURRENT_ROLE) String callerRole, @RequestBody UserForm form) {
        requireAdmin(callerRole);
        return updated(users.deleteManagedUser(requireId(form.id), caller));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Result<Void> invalidInput(IllegalArgumentException exception) {
        return Result.fail(exception.getMessage());
    }

    private static void requireAdmin(String callerRole) {
        if (!UserServiceImpl.ADMIN.equals(callerRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private static Long requireId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("账号 ID 有误");
        }
        return id;
    }

    private static ResponseEntity<Result<Void>> updated(boolean found) {
        return found ? ResponseEntity.ok(Result.ok(null))
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.fail("该账号已不存在"));
    }

    @Getter
    @Setter
    static class UserForm {
        private Long id;
        private String username;
        private String name;
        private String phone;
        private String password;
        private String role;
        private Integer status;
    }
}
