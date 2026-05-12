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

package com.nageoffer.ai.ragent.rag.aop;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.nageoffer.ai.ragent.framework.web.SseEmitterSender;
import com.nageoffer.ai.ragent.rag.config.SensitiveWordProperties;
import com.nageoffer.ai.ragent.rag.core.sensitive.SensitiveWordService;
import com.nageoffer.ai.ragent.rag.dto.MessageDelta;
import com.nageoffer.ai.ragent.rag.dto.MetaPayload;
import com.nageoffer.ai.ragent.rag.enums.SSEEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 敏感词检测 Advisor 拦截器
 * <p>
 * 在敏感词检测启用时，拦截 {@link SensitiveWordCheck} 标注的方法，
 * 对用户输入进行敏感词匹配。若命中则返回拒绝提示，阻止请求继续传递。
 * 优先级高于 {@link ChatRateLimitAspect}，避免敏感请求进入排队。
 */
@Slf4j
@Aspect
@Component
@Order(1)
@RequiredArgsConstructor
public class SensitiveWordCheckAdvisor {

    private final SensitiveWordService sensitiveWordService;
    private final SensitiveWordProperties properties;

    @Around("@annotation(com.nageoffer.ai.ragent.rag.aop.SensitiveWordCheck)")
    public Object checkSensitiveWords(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!properties.isEnabled()) {
            return joinPoint.proceed();
        }

        Object[] args = joinPoint.getArgs();
        if (args == null || args.length < 4 || !(args[3] instanceof SseEmitter emitter)) {
            return joinPoint.proceed();
        }

        String question = args[0] instanceof String q ? q : "";
        if (StrUtil.isBlank(question)) {
            return joinPoint.proceed();
        }

        String matchedWord = sensitiveWordService.findFirstSensitiveWord(question);
        if (matchedWord == null) {
            return joinPoint.proceed();
        }

        log.info("检测到敏感词 [{}]，已拦截用户输入", matchedWord);

        String conversationId = args[1] instanceof String cid ? cid : null;
        if (StrUtil.isBlank(conversationId)) {
            conversationId = IdUtil.getSnowflakeNextIdStr();
        }
        String taskId = IdUtil.getSnowflakeNextIdStr();
        SseEmitterSender sender = new SseEmitterSender(emitter);

        sender.sendEvent(SSEEventType.META.value(), new MetaPayload(conversationId, taskId));
        sender.sendEvent(SSEEventType.REJECT.value(), new MessageDelta("response", properties.getRejectMessage()));
        sender.sendEvent(SSEEventType.DONE.value(), "[DONE]");
        sender.complete();

        return null;
    }
}
