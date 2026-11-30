package course;

import java.io.IOException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@Slf4j
@RestControllerAdvice
class GlobalExceptionAdvice {
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    Result<Void> uploadTooLarge() {
        return Result.fail("图片大小不能超过 10 MB");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MultipartException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Result<Void> invalidRequest() {
        return Result.fail("请求格式有误");
    }

    @ExceptionHandler(IOException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    Result<Void> fileError(IOException exception) {
        log.error("Could not save activity image", exception);
        return Result.fail("图片保存失败");
    }
}
