package course;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.ToString;

@Data
@TableName("t_user")
public class UserPo {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String name;
    @ToString.Exclude
    private String passwordHash;
    private String displayName;
    private String phone;
    private String role;
    private Integer status;
    private LocalDateTime createdAt;
}
