package course;

import java.io.Serializable;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    int code;
    String msg;
    T data;

    public static <T> Result<T> ok(T data) {
        return Result.<T>builder().code(200).msg("ok").data(data).build();
    }

    public static <T> Result<T> fail(String message) {
        return Result.<T>builder().code(-1).msg(message).build();
    }
}
