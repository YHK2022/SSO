package tz.go.uaa.application.config;


import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class Uuid7PsqlGenerator {

    private final JdbcTemplate jdbcTemplate;
    private final String sql = "select uuid7()";

    public String generateUuid() {
        return jdbcTemplate.queryForObject(
                sql,
                (rs, _) -> rs.getString("uuid7")
        );
    }
}
