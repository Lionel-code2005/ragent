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

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.text.StrSplitter;
import cn.hutool.core.util.StrUtil;
import com.nageoffer.ai.ragent.rag.config.SensitiveWordProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 敏感词检测服务
 * <p>
 * 从文件中加载敏感词列表，提供文本检测能力。
 * 采用逐词子串匹配方式，适用于中文敏感词检测场景。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SensitiveWordService {

    private final SensitiveWordProperties properties;

    /**
     * 敏感词集合
     */
    private volatile Set<String> sensitiveWords = Set.of();

    /**
     * 初始化：从 classpath 文件加载敏感词
     */
    @PostConstruct
    public void init() {
        if (!properties.isEnabled()) {
            log.info("敏感词检测未启用，跳过加载");
            return;
        }
        try {
            String content = ResourceUtil.readUtf8Str(properties.getWordFilePath());
            List<String> words = StrSplitter.split(content, '\n', true, true);
            Set<String> set = new HashSet<>(words.size());
            for (String word : words) {
                String trimmed = word.trim();
                if (StrUtil.isNotBlank(trimmed) && !trimmed.startsWith("#")) {
                    set.add(trimmed);
                }
            }
            this.sensitiveWords = Set.copyOf(set);
            log.info("敏感词加载完成，共 {} 个", set.size());
        } catch (Exception e) {
            log.warn("加载敏感词文件失败: {}", e.getMessage());
            this.sensitiveWords = Set.of();
        }
    }

    /**
     * 检测文本是否包含敏感词
     *
     * @param text 待检测文本
     * @return 包含敏感词返回 true，否则 false
     */
    public boolean containsSensitiveWord(String text) {
        if (StrUtil.isBlank(text) || sensitiveWords.isEmpty()) {
            return false;
        }
        for (String word : sensitiveWords) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检测文本是否包含敏感词，并返回第一个匹配的敏感词
     *
     * @param text 待检测文本
     * @return 第一个匹配的敏感词，无匹配返回 null
     */
    public String findFirstSensitiveWord(String text) {
        if (StrUtil.isBlank(text) || sensitiveWords.isEmpty()) {
            return null;
        }
        for (String word : sensitiveWords) {
            if (text.contains(word)) {
                return word;
            }
        }
        return null;
    }

    /**
     * 获取已加载的敏感词数量
     */
    public int wordCount() {
        return sensitiveWords.size();
    }
}
