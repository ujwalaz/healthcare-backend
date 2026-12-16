package com.healthcare.repository;

import com.healthcare.exception.AuthRequestBusyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthTransactionLock {
    private final JdbcTemplate jdbc;

    public void acquire(String resource) {
        Integer result = jdbc.queryForObject("""
                DECLARE @result INT;
                EXEC @result = sys.sp_getapplock @Resource = ?, @LockMode = 'Exclusive',
                    @LockOwner = 'Transaction', @LockTimeout = 5000;
                SELECT @result;
                """, Integer.class, "healthcare:auth:" + resource);
        if (result == null || result < 0) {
            log.error("SQL Server authentication transaction lock failed with result={}", result);
            throw new AuthRequestBusyException();
        }
    }
}