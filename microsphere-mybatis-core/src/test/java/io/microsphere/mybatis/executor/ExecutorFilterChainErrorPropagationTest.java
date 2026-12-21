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

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static io.microsphere.mybatis.executor.ExecutorsTest.mockExecutor;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Error propagation test for {@link ExecutorFilterChain}.
 *
 * @see ExecutorFilterChain
 */
class ExecutorFilterChainErrorPropagationTest {

    static class SampleError extends Error {
        SampleError(String message) {
            super(message);
        }
    }

    private static ExecutorFilterChain chainWith(ExecutorFilter filter) {
        return new ExecutorFilterChain(mockExecutor(), null, filter);
    }

    @Test
    void testErrorFromFilterIsNotWrapped() {
        SampleError error = new SampleError("filter boom");
        ExecutorFilter filter = new ExecutorFilter() {
            @Override
            public int update(MappedStatement ms, Object parameter, ExecutorFilterChain chain) {
                throw error;
            }
        };
        ExecutorFilterChain chain = chainWith(filter);
        SampleError thrown = assertThrows(SampleError.class, () -> chain.update(null, null));
        assertSame(error, thrown);
    }

    @Test
    void testErrorFromDelegateIsNotWrapped() {
        SampleError error = new SampleError("delegate boom");
        Executor executor = mockExecutor((proxy, method, args) -> {
            throw error;
        });
        ExecutorFilterChain chain = new ExecutorFilterChain(executor, null, new ExecutorFilter() {
        });
        SampleError thrown = assertThrows(SampleError.class, () -> chain.update(null, null));
        assertSame(error, thrown);
    }

    @Test
    void testExceptionIsStillHandledByFailureHandler() {
        SQLException failure = new SQLException("db boom");
        ExecutorFilter filter = new ExecutorFilter() {
            @Override
            public int update(MappedStatement ms, Object parameter, ExecutorFilterChain chain) throws SQLException {
                throw failure;
            }
        };
        ExecutorFilterChain chain = chainWith(filter);
        SQLException thrown = assertThrows(SQLException.class, () -> chain.update(null, null));
        assertSame(failure, thrown);
    }

    @Test
    void testFailureHandlerFailureKeepsOriginalFailure() {
        SQLException error = new SQLException("db boom");
        IllegalStateException handlerFailure = new IllegalStateException("handler boom");
        ExecutorFilterChain chain = new ExecutorFilterChain(mockExecutor(), null, new ExecutorFilter() {
        });
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> chain.process(f -> {
                    throw error;
                }, e -> null, failure -> {
                    throw handlerFailure;
                }));
        assertSame(handlerFailure, thrown);
        assertTrue(thrown.getSuppressed().length == 1 && thrown.getSuppressed()[0] == error,
                "original failure must be attached as suppressed");
    }
}
