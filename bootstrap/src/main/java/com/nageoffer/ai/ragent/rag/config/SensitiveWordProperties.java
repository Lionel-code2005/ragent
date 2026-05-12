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

package com.nageoffer.ai.ragent.rag.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 敏感词检测配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rag.sensitive-check")
public class SensitiveWordProperties {

    /**
     * 是否开启敏感词检测，默认关闭
     */
    private boolean enabled = false;

    /**
     * 敏感词文件路径（classpath 路径），默认使用内置文件
     */
    private String wordFilePath = "sensitive-words.txt";

    /**
     * 检测到敏感词时的提示消息
     */
    private String rejectMessage = "您的问题包含敏感内容，请调整后重新提问";
}
