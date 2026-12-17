package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;

import java.util.Map;

@Component
public class MemberRepository {

    private static final RowMapper<Member> MEMBER_ROW_MAPPER =
            (rs, rowNum) -> new Member(rs.getString("member_id"), rs.getInt("money"));

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MemberRepository(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(final Member member) {
        jdbcTemplate.update("insert into member(member_id, money) values (:memberId, :money)",
                Map.of("memberId", member.getMemberId(), "money", member.getMoney()));
    }

    public Member findById(final String memberId) {
        return jdbcTemplate.queryForObject("select member_id, money from member where member_id = :memberId",
                Map.of("memberId", memberId), MEMBER_ROW_MAPPER);
    }

    public void update(final Member member) {
        jdbcTemplate.update("update member set money = :money where member_id = :memberId",
                Map.of("money", member.getMoney(), "memberId", member.getMemberId()));
    }

    public void delete(final String memberId) {
        jdbcTemplate.update("delete from member where member_id = :memberId", Map.of("memberId", memberId));
    }
}
