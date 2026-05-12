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

package com.nageoffer.ai.ragent.rag.core.sensitive;

import com.nageoffer.ai.ragent.rag.config.SensitiveWordProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 敏感词检测服务单元测试
 */
class SensitiveWordServiceTest {

    private SensitiveWordService service;
    private SensitiveWordProperties properties;

    @BeforeEach
    void setUp() {
        properties = new SensitiveWordProperties();
        properties.setEnabled(true);
        service = new SensitiveWordService(properties);

        // 注入测试用的敏感词集合
        ReflectionTestUtils.setField(service, "sensitiveWords", Set.of("莱妞", "投机", "违禁"));
    }

    @Test
    void shouldDetectExactMatch() {
        assertTrue(service.containsSensitiveWord("莱妞"));
    }

    @Test
    void shouldDetectSensitiveWordEmbeddedInText() {
        assertTrue(service.containsSensitiveWord("我想找莱妞办点事"));
    }

    @Test
    void shouldDetectAllSensitiveWords() {
        assertTrue(service.containsSensitiveWord("今天去莱妞那里投机了一下"));
    }

    @Test
    void shouldPassCleanText() {
        assertFalse(service.containsSensitiveWord("今天天气真好，去哪里玩？"));
    }

    @Test
    void shouldPassEmptyOrNullText() {
        assertFalse(service.containsSensitiveWord(""));
        assertFalse(service.containsSensitiveWord(null));
    }

    @Test
    void shouldReturnFirstMatch() {
        assertEquals("莱妞", service.findFirstSensitiveWord("莱妞今天怎么样"));
        assertEquals("投机", service.findFirstSensitiveWord("投机取巧"));
        assertEquals("违禁", service.findFirstSensitiveWord("这是违禁内容"));
    }

    @Test
    void shouldReturnNullForCleanText() {
        assertNull(service.findFirstSensitiveWord("今天天气不错"));
    }

    @Test
    void shouldNotDetectWhenDisabled() {
        properties.setEnabled(false);
        // 重新初始化（enabled=false 时不会替换敏感词集合，但这里 Set.of() 是默认值）
        assertFalse(service.containsSensitiveWord("莱妞"));
    }
}
