package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 순수 JDBC을 이용한 데이터 control
 */
@Component
public class MemberRepository {

    public int save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

        final int rows = con.createStatement().executeUpdate(sql);

        con.commit();
        return rows;
    }

    public Member findById(final Connection con, final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = '" + memberId + "'";

        try (ResultSet result = con.createStatement().executeQuery(sql)) {
            if (!result.next()) {
                return null;
            }
            String id = result.getString("member_id");
            int money = result.getInt("money");
            return new Member(id, money);
        }
    }

    public int update(final Connection con, final Member member) throws SQLException {
        final String sql = "update member set member_id = '" + member.getMemberId() + "', money = " + member.getMoney() + " where member_id = '" + member.getMemberId() + "'";

        int rows = con.createStatement().executeUpdate(sql);
        con.commit();

        return rows;
    }

    public int delete(final Connection con, final Member member) throws SQLException {
        final String sql = "delete from member where member_id = '" + member.getMemberId() + "'";

        int rows = con.createStatement().executeUpdate(sql);
        con.commit();

        return rows;
    }
}
