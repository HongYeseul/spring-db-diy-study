package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;
import com.diy.framework.data.DataSourceUtils;
import com.diy.framework.data.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final DataSource dataSource;

    public MemberService(final MemberRepository memberRepository, final DataSource dataSource) {
        this.memberRepository = memberRepository;
        this.dataSource = dataSource;
    }

    public void transfer(
            final String fromId,
            final String toId,
            final int money
    ) throws SQLException {
        try (Connection connection = DataSourceUtils.getConnection(dataSource)) {
            connection.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, connection);

            try {
                final Member from = memberRepository.findById(fromId);
                final Member to = memberRepository.findById(toId);

                memberRepository.update(new Member(fromId, from.getMoney() - money));
                if (to.getMemberId().equals("ex")) {
                    throw new IllegalStateException("이체중 예외 발생");
                }
                memberRepository.update(new Member(toId, to.getMoney() + money));

                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                TransactionSynchronizationManager.unbindResource(dataSource);
            }
        }
    }

}
