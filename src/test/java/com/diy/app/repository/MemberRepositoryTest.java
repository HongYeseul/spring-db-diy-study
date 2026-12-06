package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.JDBCContext;
import com.diy.framework.jdbc.JDBCStatement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private MemberRepository repository;
    Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource();
        JDBCContext jdbcContext = new JDBCContext(dataSource);

        this.repository = new MemberRepository(dataSource, jdbcContext);
        this.connection = dataSource.getConnection();

        String sql = "CREATE TABLE IF NOT EXISTS member (member_id VARCHAR(255) PRIMARY KEY, money INT)";
        jdbcContext.workWithStatementStrategy(new JDBCStatement(sql));
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    @Nonnull
    private static Member createMember() {
        Member member = new Member("y", 1000);
        return member;
    }

    private Member saveMember() throws SQLException {
        Member member = createMember();
        repository.save(member);

        return member;
    }

    @Test
    @DisplayName("멤버 정보를 저장한다")
    void save() throws SQLException {
        Member member = createMember();
        int result = repository.save(member);

        assertThat(result).isEqualTo(1);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 찾는다")
    void findById() throws SQLException {
        Member member = saveMember();
        Member result = repository.findById(member.getMemberId());

        assertThat(result).isEqualTo(member);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 업데이트한다")
    void update() throws SQLException {
        int money = 2000;
        Member member = saveMember();
        member.setMoney(money);

        int result = repository.update(member);

        Member updatedMember = repository.findById(member.getMemberId());
        assertThat(result).isEqualTo(1);
        assertThat(updatedMember.getMoney()).isEqualTo(money);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 삭제한다")
    void delete() throws SQLException {
        Member member = saveMember();
        int result = repository.delete(member);

        assertThat(result).isEqualTo(1);
        assertThat(repository.findById(member.getMemberId()))
                .isNull();
    }
}