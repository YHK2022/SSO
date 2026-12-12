package tz.go.uaa.application.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseError {

    private String param;
    private String error;

    @Override
    public String toString() {
        return "{" +
                "param='" + param + '\'' +
                ", error='" + error + '\'' +
                '}';
    }
}
