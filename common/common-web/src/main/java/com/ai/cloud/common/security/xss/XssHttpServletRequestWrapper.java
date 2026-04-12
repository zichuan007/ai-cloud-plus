package com.ai.cloud.common.security.xss;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

import org.springframework.web.util.HtmlUtils;

/**
 * XSS 请求包装器
 * 对请求参数进行 HTML 转义
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-12
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        if (value != null) {
            return HtmlUtils.htmlEscape(value);
        }
        return value;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> originalParams = super.getParameterMap();
        Map<String, String[]> escapedParams = new HashMap<>();

        for (Map.Entry<String, String[]> entry : originalParams.entrySet()) {
            String[] originalValues = entry.getValue();
            String[] escapedValues = new String[originalValues.length];

            for (int i = 0; i < originalValues.length; i++) {
                escapedValues[i] = HtmlUtils.htmlEscape(originalValues[i]);
            }

            escapedParams.put(entry.getKey(), escapedValues);
        }

        return escapedParams;
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }

        String[] escapedValues = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            escapedValues[i] = HtmlUtils.htmlEscape(values[i]);
        }
        return escapedValues;
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        if (value != null) {
            return HtmlUtils.htmlEscape(value);
        }
        return value;
    }
}
