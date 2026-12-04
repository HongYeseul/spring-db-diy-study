package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 순수 JDBC을 이용한 데이터 control
 */
@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int save(final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        }
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = '" + memberId + "'";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                return null;
            }
            String id = resultSet.getString("member_id");
            int money = resultSet.getInt("money");
            return new Member(id, money);
        }
    }

    public int update(final Member member) throws SQLException {
        final String sql = "update member set member_id = '" + member.getMemberId() + "', money = " + member.getMoney() + " where member_id = '" + member.getMemberId() + "'";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();) {
            return statement.executeUpdate(sql);
        }
    }

    public int delete(final Member member) throws SQLException {
        final String sql = "delete from member where member_id = '" + member.getMemberId() + "'";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        }
    }
}
