package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.ApplicationContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    final private String url = "jdbc:h2:mem:testdb";
    final private String username = "sa";
    final private String password = "";

    private MemberRepository repository;
    Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        ApplicationContext context = new ApplicationContext("com.diy.app.repository");
        context.initialize();
        repository = context.getBean(MemberRepository.class);

        this.connection = DriverManager.getConnection(url, username, password);
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS member (member_id VARCHAR(255) PRIMARY KEY, money INT)"
            );
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Nonnull
    private static Member createMember() {
        Member member = new Member("y", 1000);
        return member;
    }

    private Member saveMember() throws SQLException {
        Member member = createMember();
        repository.save(connection, member);

        return member;
    }

    @Test
    @DisplayName("멤버 정보를 저장한다")
    void save() throws SQLException {
        Member member = createMember();
        int result = repository.save(connection, member);

        assertThat(result).isEqualTo(1);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 찾는다")
    void findById() throws SQLException {
        Member member = saveMember();
        Member result = repository.findById(connection, member.getMemberId());

        assertThat(result).isEqualTo(member);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 업데이트한다")
    void update() throws SQLException {
        int money = 2000;
        Member member = saveMember();
        member.setMoney(money);

        int result = repository.update(connection, member);

        Member updatedMember = repository.findById(connection, member.getMemberId());
        assertThat(result).isEqualTo(1);
        assertThat(updatedMember.getMoney()).isEqualTo(money);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 삭제한다")
    void delete() throws SQLException {
        Member member = saveMember();
        int result = repository.delete(connection, member);

        assertThat(result).isEqualTo(1);
        assertThat(repository.findById(connection, member.getMemberId()))
                .isNull();
    }
}