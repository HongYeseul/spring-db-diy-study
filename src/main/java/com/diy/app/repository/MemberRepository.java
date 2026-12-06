package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JDBCContext;
import com.diy.framework.jdbc.JDBCStatement;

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
    private final JDBCContext jdbcContext;

    public MemberRepository(DataSource dataSource, JDBCContext context) {
        this.dataSource = dataSource;
        this.jdbcContext = context;
    }

    public int save(final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (?, ?)";

        return jdbcContext.workWithStatementStrategy(
                new JDBCStatement(
                        sql,
                        member.getMemberId(),
                        member.getMoney()
                )
        );
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";

        // TODO 로직 분리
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

        return jdbcContext.workWithStatementStrategy(
                new JDBCStatement(
                        sql,
                        member.getMemberId(),
                        member.getMoney(),
                        member.getMemberId()
                )
        );
    }

    public int delete(final Member member) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        return jdbcContext.workWithStatementStrategy(
                new JDBCStatement(
                        sql,
                        member.getMemberId()
                )
        );
    }
}
