/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.microsphere.mybatis.executor;

import io.microsphere.logging.Logger;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.transaction.Transaction;

import java.sql.SQLException;
import java.util.List;

import static io.microsphere.logging.LoggerFactory.getLogger;

/**
 * {@link ExecutorFilter} for Logging with debug level
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   // Register as a filter to log all Executor operations at debug level
 *   ExecutorFilter loggingFilter = new LoggingExecutorFilter();
 *   InterceptingExecutorInterceptor interceptor =
 *       new InterceptingExecutorInterceptor(new ExecutorFilter[]{loggingFilter});
 *   configuration.addInterceptor(interceptor);
 * }</pre>
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see ExecutorFilter
 * @since 1.0.0
 */
public class LoggingExecutorFilter implements ExecutorFilter {

    private final static Logger logger = getLogger(LoggingExecutorFilter.class);

    @Override
    public int update(MappedStatement ms, Object parameter, ExecutorFilterChain chain) throws SQLException {
        logger.debug("update() : {} , {} , {}", ms, parameter, chain);
        return ExecutorFilter.super.update(ms, parameter, chain);
    }

    @Override
    public <E> List<E> query(MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, CacheKey cacheKey, BoundSql boundSql, ExecutorFilterChain chain) throws SQLException {
        logger.debug("query() : {} , {} , {} , {} , {} , {} , {}", ms, parameter, rowBounds, resultHandler, cacheKey, boundSql, chain);
        return ExecutorFilter.super.query(ms, parameter, rowBounds, resultHandler, cacheKey, boundSql, chain);
    }

    @Override
    public <E> List<E> query(MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, ExecutorFilterChain chain) throws SQLException {
        logger.debug("query() : {} , {} , {} , {} , {}", ms, parameter, rowBounds, resultHandler, chain);
        return ExecutorFilter.super.query(ms, parameter, rowBounds, resultHandler, chain);
    }

    @Override
    public <E> Cursor<E> queryCursor(MappedStatement ms, Object parameter, RowBounds rowBounds, ExecutorFilterChain chain) throws SQLException {
        logger.debug("queryCursor() : {} , {} , {} , {}", ms, parameter, rowBounds, chain);
        return ExecutorFilter.super.queryCursor(ms, parameter, rowBounds, chain);
    }

    @Override
    public void commit(boolean required, ExecutorFilterChain chain) throws SQLException {
        logger.debug("commit() : {} , {}", required, chain);
        ExecutorFilter.super.commit(required, chain);
    }

    @Override
    public void rollback(boolean required, ExecutorFilterChain chain) throws SQLException {
        logger.debug("rollback() : {} , {}", required, chain);
        ExecutorFilter.super.rollback(required, chain);
    }

    @Override
    public CacheKey createCacheKey(MappedStatement ms, Object parameter, RowBounds rowBounds, BoundSql boundSql, ExecutorFilterChain chain) {
        logger.debug("createCacheKey() : {} , {} , {} , {} , {}", ms, parameter, rowBounds, boundSql, chain);
        return ExecutorFilter.super.createCacheKey(ms, parameter, rowBounds, boundSql, chain);
    }

    @Override
    public void deferLoad(MappedStatement ms, MetaObject resultObject, String property, CacheKey key, Class<?> targetType, ExecutorFilterChain chain) {
        logger.debug("deferLoad() : {} , {} , {} , {} , {} , {}", ms, resultObject, property, key, targetType, chain);
        ExecutorFilter.super.deferLoad(ms, resultObject, property, key, targetType, chain);
    }

    @Override
    public Transaction getTransaction(ExecutorFilterChain chain) {
        logger.debug("getTransaction() : {}", chain);
        return ExecutorFilter.super.getTransaction(chain);
    }

    @Override
    public void close(boolean forceRollback, ExecutorFilterChain chain) {
        logger.debug("close() : {} , {}", forceRollback, chain);
        ExecutorFilter.super.close(forceRollback, chain);
    }
}
