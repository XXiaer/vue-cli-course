package course;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Set;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserPo> {
    static final String ADMIN = "admin";
    private static final String STUDENT = "student";
    private static final Set<String> ROLES = Set.of(ADMIN, "teacher", STUDENT);

    private final PasswordEncoder passwordEncoder;
    private final UserMapstruct userConverter;

    public UserServiceImpl(PasswordEncoder passwordEncoder, UserMapstruct userConverter) {
        this.passwordEncoder = passwordEncoder;
        this.userConverter = userConverter;
    }

    public UserDto authenticate(String name, String password) {
        if (!validName(name) || !validPassword(password)) {
            return null;
        }
        UserPo user = findByName(name);
        if (user == null || user.getStatus() != 1 || !passwordEncoder.matches(password, user.getPasswordHash())) {
            return null;
        }
        return userConverter.toDto(user);
    }

    public void createInitialUser(String name, String password) {
        if (!validName(name) || !validPassword(password)) {
            throw new IllegalArgumentException("Course account requires a username of 1–80 characters and a password of 1–72 UTF-8 bytes");
        }
        if (findByName(name) != null) {
            return;
        }
        insertUser(name, password, null, null, STUDENT, 1);
    }

    void createInitialAdmin(String username, String password) {
        if (!validName(username) || !validPassword(password) || password.length() < 12) {
            throw new IllegalArgumentException("Course admin requires a valid username and a password of at least 12 characters");
        }
        UserPo current = findByName(username);
        if (current == null && insertUser(username, password, "课程管理员", null, ADMIN, 1)) {
            return;
        }
        current = findByName(username);
        if (current == null || !ADMIN.equals(current.getRole())) {
            throw new IllegalStateException("Configure an unused COURSE_ADMIN_USERNAME");
        }
    }

    boolean register(String name, String password) {
        String username = name == null ? null : name.strip();
        if (!validName(username)) {
            throw new IllegalArgumentException("用户名需为 1–80 个字符");
        }
        if (!validPassword(password) || password.codePointCount(0, password.length()) < 8) {
            throw new IllegalArgumentException("密码至少需要 8 个字符，且不能超过 72 字节");
        }
        return insertUser(username, password, null, null, STUDENT, 1);
    }

    UserPo findActiveUser(Long id) {
        return lambdaQuery().select(UserPo::getId, UserPo::getRole)
                .eq(UserPo::getId, id).eq(UserPo::getStatus, 1).one();
    }

    IPage<UserListItem> listUsers(Long caller, boolean canManage, int page, int pageSize, String keyword, String role) {
        String term = keyword.strip();
        if (page < 1 || pageSize < 1 || pageSize > 100 || term.length() > 80
                || (!role.isEmpty() && !ROLES.contains(role))) {
            throw new IllegalArgumentException("用户列表查询条件有误");
        }
        String pattern = term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return lambdaQuery()
                .select(UserPo::getId, UserPo::getName, UserPo::getDisplayName, UserPo::getPhone,
                        UserPo::getRole, UserPo::getStatus, UserPo::getCreatedAt)
                .eq(!canManage, UserPo::getId, caller)
                .eq(!role.isEmpty(), UserPo::getRole, role)
                .and(!term.isEmpty(), query -> query.like(UserPo::getName, pattern)
                        .or().like(UserPo::getDisplayName, pattern).or().like(UserPo::getPhone, pattern))
                .orderByDesc(UserPo::getId)
                .page(new Page<>(page, pageSize))
                .convert(userConverter::toListItem);
    }

    boolean addManagedUser(String username, String password, String name, String phone, String role, Integer status) {
        if (username == null || !username.matches("[a-zA-Z][a-zA-Z0-9_]{2,15}")) {
            throw new IllegalArgumentException("账号须以字母开头，含 3–16 位字母、数字或下划线");
        }
        if (!validPassword(password) || password.length() < 6 || password.length() > 20) {
            throw new IllegalArgumentException("初始密码需为 6–20 个字符，且不能超过 72 字节");
        }
        validateProfile(name, phone, role, status);
        return insertUser(username, password, name.strip(), normalizePhone(phone), role, status);
    }

    boolean editManagedUser(Long id, Long caller, String name, String phone, String role, Integer status) {
        validateProfile(name, phone, role, status);
        if (caller.equals(id) && (!ADMIN.equals(role) || status == 0)) {
            throw new IllegalArgumentException("不能禁用当前账号或修改其管理员角色");
        }
        return lambdaUpdate().eq(UserPo::getId, id).set(UserPo::getDisplayName, name.strip())
                .set(UserPo::getPhone, normalizePhone(phone)).set(UserPo::getRole, role)
                .set(UserPo::getStatus, status).update();
    }

    boolean changeStatus(Long id, Long caller, Integer status) {
        validateStatus(status);
        if (caller.equals(id) && status == 0) {
            throw new IllegalArgumentException("不能禁用当前账号");
        }
        return lambdaUpdate().eq(UserPo::getId, id).set(UserPo::getStatus, status).update();
    }

    boolean deleteManagedUser(Long id, Long caller) {
        if (caller.equals(id)) {
            throw new IllegalArgumentException("不能删除当前账号");
        }
        return removeById(id);
    }

    private static void validateProfile(String name, String phone, String role, Integer status) {
        if (name == null || name.isBlank() || name.strip().length() > 12) {
            throw new IllegalArgumentException("姓名需为 1–12 个字符");
        }
        if (phone != null && !phone.isBlank() && !phone.strip().matches("1[3-9][0-9]{9}")) {
            throw new IllegalArgumentException("请输入正确的 11 位手机号");
        }
        if (role == null || !ROLES.contains(role)) {
            throw new IllegalArgumentException("请选择有效角色");
        }
        validateStatus(status);
    }

    private static void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("账号状态有误");
        }
    }

    private static String normalizePhone(String phone) {
        return phone == null || phone.isBlank() ? null : phone.strip();
    }

    private boolean insertUser(String name, String password, String displayName, String phone, String role, int status) {
        UserPo user = new UserPo();
        user.setName(name);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(status);
        user.setCreatedAt(LocalDateTime.now());
        try {
            save(user);
            return true;
        } catch (DuplicateKeyException duplicate) {
            if (findByName(name) == null) {
                throw duplicate;
            }
            return false;
        }
    }

    private UserPo findByName(String name) {
        return lambdaQuery().eq(UserPo::getName, name).one();
    }

    private static boolean validName(String name) {
        return name != null && !name.isBlank() && name.length() <= 80;
    }

    private static boolean validPassword(String password) {
        return password != null && !password.isBlank()
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
