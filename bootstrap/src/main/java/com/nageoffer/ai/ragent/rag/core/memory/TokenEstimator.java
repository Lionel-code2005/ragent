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

package com.nageoffer.ai.ragent.rag.core.memory;

/**
 * Token 数量估算工具，基于规则而非 tokenizer，适合滑动窗口截断场景。
 * <p>
 * 中文字符按 1.5 token/字，英文单词按 1.3 token/词估算。
 * </p>
 */
public final class TokenEstimator {

    private static final double DEFAULT_CN_CHAR_RATIO = 1.5;
    private static final double DEFAULT_EN_WORD_RATIO = 1.3;

    private TokenEstimator() {
    }

    /**
     * 估算文本的 token 数量，使用默认比率。
     */
    public static int estimate(String text) {
        return estimate(text, DEFAULT_CN_CHAR_RATIO, DEFAULT_EN_WORD_RATIO);
    }

    /**
     * 估算文本的 token 数量。
     *
     * @param text        待估算文本
     * @param cnCharRatio 中文字符→token 比率
     * @param enWordRatio 英文单词→token 比率
     * @return 估算 token 数，向上取整
     */
    public static int estimate(String text, double cnCharRatio, double enWordRatio) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        int cnChars = 0;
        int enWords = 0;
        boolean inWord = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (isCJK(c)) {
                cnChars++;
                if (inWord) {
                    enWords++;
                    inWord = false;
                }
            } else if (Character.isLetter(c)) {
                inWord = true;
            } else {
                if (inWord) {
                    enWords++;
                    inWord = false;
                }
            }
        }
        if (inWord) {
            enWords++;
        }

        return (int) Math.ceil(cnChars * cnCharRatio + enWords * enWordRatio);
    }

    private static boolean isCJK(char c) {
        return (c >= 0x4E00 && c <= 0x9FFF)
                || (c >= 0x3400 && c <= 0x4DBF)
                || (c >= 0x20000 && c <= 0x2A6DF)
                || (c >= 0xF900 && c <= 0xFAFF);
    }
}