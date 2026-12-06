package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
        final String sql = "insert into member(member_id, money) values (?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getMemberId());
            statement.setInt(2, member.getMoney());
            return statement.executeUpdate();
        }
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                String id = resultSet.getString("member_id");
                int money = resultSet.getInt("money");
                return new Member(id, money);
            }
        }
    }

    public int update(final Member member) throws SQLException {
        final String sql = "update member set member_id = ?, money = ? where member_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);) {
            statement.setString(1, member.getMemberId());
            statement.setInt(2, member.getMoney());
            statement.setString(3, member.getMemberId());

            return statement.executeUpdate();
        }
    }

    public int delete(final Member member) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getMemberId());

            return statement.executeUpdate();
        }
    }
}
