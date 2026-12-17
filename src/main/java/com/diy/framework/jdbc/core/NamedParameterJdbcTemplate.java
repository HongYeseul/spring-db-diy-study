package com.diy.framework.jdbc.core;

import com.diy.framework.context.annotation.Component;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class NamedParameterJdbcTemplate {

    private static final Pattern PARAMETER = Pattern.compile(":(\\w+)");

    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(final String sql, final Map<String, ?> paramMap) {
        return jdbcTemplate.update(preparedStatementCreator(sql, paramMap));
    }

    public <T> List<T> query(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
        return jdbcTemplate.query(preparedStatementCreator(sql, paramMap), rowMapper);
    }

    public <T> T queryForObject(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
        return query(sql, paramMap, rowMapper).getFirst();
    }

    /**
     * 이름 기반 SQL 을 ? 기반으로 바꾸고, 이름이 나온 순서대로 값을 바인딩하는 Creator 를 만든다.
     */
    private PreparedStatementCreator preparedStatementCreator(final String sql, final Map<String, ?> paramMap) {
        final List<Object> args = new ArrayList<>();
        final String parsedSql = PARAMETER.matcher(sql).replaceAll(match -> {
            args.add(paramMap.get(match.group(1)));
            return "?";
        });

        return con -> {
            final PreparedStatement statement = con.prepareStatement(parsedSql);
            for (int i = 0; i < args.size(); i++) {
                statement.setObject(i + 1, args.get(i));
            }
            return statement;
        };
    }
}
