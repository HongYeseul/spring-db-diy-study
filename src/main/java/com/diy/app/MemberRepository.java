package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;

@Component
public class MemberRepository {

    private static final RowMapper<Member> MEMBER_ROW_MAPPER =
            (rs, rowNum) -> new Member(rs.getString("member_id"), rs.getInt("money"));

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(final Member member) {
        jdbcTemplate.update("insert into member(member_id, money) values (?, ?)", member.getMemberId(), member.getMoney());
    }

    public Member findById(final String memberId) {
        return jdbcTemplate.queryForObject("select member_id, money from member where member_id = ?", MEMBER_ROW_MAPPER, memberId);
    }

    public void update(final Member member) {
        jdbcTemplate.update("update member set money = ? where member_id = ?", member.getMoney(), member.getMemberId());
    }

    public void delete(final String memberId) {
        jdbcTemplate.update("delete from member where member_id = ?", memberId);
    }
}
