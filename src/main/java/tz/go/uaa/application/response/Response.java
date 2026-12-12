package tz.go.uaa.application.response;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Setter
@Getter
public class Response<T> {

    private String requestId;

    private String message;

    private Boolean status;

    private Integer code;

    private T data;

    private List<ResponseError> errors = new ArrayList<>();

    public Response() {
    }

    public Response(Boolean status) {
        this.status = status;
    }

    public Response(Map<String, Object> errors) {
        this.status = false;
        this.errors = errors == null
                ? new ArrayList<>()
                : errors.entrySet().stream().map(err
                -> new ResponseError(err.getKey(), err.getValue().toString())).toList();
        this.code = ResponseCode.VALIDATION_ERROR;
        this.message = "Validation failed";
        this.data = null;
    }

    public Response(Boolean status, Integer code, T data) {
        this.status = status;
        this.data = data;
        this.code = code;
    }

    public Response(Boolean status, Integer code, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.code = code;
    }

    public Response(Boolean status, Integer code, String message, T data, List<ResponseError> errors) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.code = code;
        this.errors = errors;
    }

    @Override
    public String toString() {
        return "Response{" +
                "requestId='" + requestId + '\'' +
                ", message='" + message + '\'' +
                ", status=" + status +
                ", code=" + code +
                ", data=" + data +
                ", errors=" + errors +
                '}';
    }
}