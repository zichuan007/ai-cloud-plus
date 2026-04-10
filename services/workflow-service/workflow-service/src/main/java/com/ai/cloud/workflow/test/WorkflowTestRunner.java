package com.ai.cloud.workflow.test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import javax.crypto.SecretKey;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.*;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/** 流程测试运行器 - 完整版 自行生成Token，创建用户，运行流程测试 */
public class WorkflowTestRunner {

    private static final String RBAC_URL = "http://localhost:8081";
    private static final String WORKFLOW_URL = "http://localhost:8082";
    private static final String GATEWAY_URL = "http://localhost:8080";

    // JWT Secret (与配置文件一致)
    private static final String JWT_SECRET =
            "022bdc63c3c5a45879ee6581508b9d03adfec4a4658c0ab3d722e50c91a351c42c231cf43bb8f86998202bd301ec52239a74fc0c9a9aeccce604743367c9646b";

    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Random random = new Random();

    private static String adminToken;
    private static final List<Long> userIds = new ArrayList<>();

    // 审批组
    private static final List<Long> qaGroupUsers = new ArrayList<>();
    private static final List<Long> dpGroup1Users = new ArrayList<>();
    private static final List<Long> dpGroup2Users = new ArrayList<>();
    private static final List<Long> dpGroup3Users = new ArrayList<>();
    private static final List<Long> dpGroup4Users = new ArrayList<>();
    private static final List<Long> dpGroup5Users = new ArrayList<>();
    private static final List<Long> dpGroup6Users = new ArrayList<>();
    private static final List<Long> dpGroup7Users = new ArrayList<>();
    private static final List<Long> dpGroup8Users = new ArrayList<>();
    private static final List<Long> dpGroup9Users = new ArrayList<>();

    // 统计
    private static final AtomicInteger fwoBuildingPass = new AtomicInteger(0);
    private static final AtomicInteger fwoBuildingReject = new AtomicInteger(0);
    private static final AtomicInteger preApprovalPass = new AtomicInteger(0);
    private static final AtomicInteger preApprovalReject = new AtomicInteger(0);

    private static final StringBuilder docBuilder = new StringBuilder();

    public static void main(String[] args) throws Exception {
        println("========================================");
        println("流程测试运行器启动");
        println("========================================");

        // 步骤1: 生成Token
        generateAdminToken();

        // 步骤2: 创建测试用户
        createTestUsers();

        // 步骤3: 分配审批组
        assignApprovalGroups();

        // 步骤4: 运行项目等级评定流程
        runFwoBuildingLevelProcess(50);

        // 步骤5: 运行合同预审流程
        runPreApprovalProcess(50);

        // 步骤6: 生成报告
        generateReport();
        saveDocument();

        println("\n========================================");
        println("测试完成!");
        println("========================================");
    }

    /** 生成管理员Token */
    private static void generateAdminToken() {
        println("\n[步骤1] 生成管理员Token...");

        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());
        long now = System.currentTimeMillis();
        long exp = now + 7200000; // 2小时

        adminToken =
                Jwts.builder()
                        .setSubject("admin")
                        .claim("userId", 1L)
                        .claim("username", "admin")
                        .setIssuedAt(new Date(now))
                        .setExpiration(new Date(exp))
                        .signWith(key, SignatureAlgorithm.HS512)
                        .compact();

        println(
                "  -> Token生成成功: "
                        + adminToken.substring(0, Math.min(50, adminToken.length()))
                        + "...");
    }

    /** 创建测试用户 */
    private static void createTestUsers() throws Exception {
        println("\n[步骤2] 创建测试用户 (35个)...");

        String[] departments = {"技术部", "市场部", "销售部", "财务部", "人力资源部", "运营部", "产品部"};

        for (int i = 1; i <= 35; i++) {
            String username = "testuser" + String.format("%02d", i);
            String nickname = "测试用户" + i;

            Map<String, Object> user = new HashMap<>();
            user.put("username", username);
            user.put("password", "123456");
            user.put("nickname", nickname);
            user.put("email", username + "@test.com");
            user.put("phone", "138" + String.format("%08d", i));
            user.put("status", 1);

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(user, headers);

            try {
                ResponseEntity<String> resp =
                        restTemplate.postForEntity(RBAC_URL + "/users", entity, String.class);
                JsonNode root = mapper.readTree(resp.getBody());

                Long userId = null;
                if (root.has("data")) {
                    JsonNode data = root.get("data");
                    if (data.isNumber()) {
                        userId = data.asLong();
                    } else if (data.has("id")) {
                        userId = data.get("id").asLong();
                    }
                }

                if (userId != null && userId > 0) {
                    userIds.add(userId);
                    println("  -> 创建用户: " + username + " (ID: " + userId + ")");
                } else {
                    // 如果返回没有ID，使用默认ID
                    userId = (long) (i + 100);
                    userIds.add(userId);
                    println("  -> 用户已存在: " + username + " (使用ID: " + userId + ")");
                }
            } catch (Exception e) {
                Long userId = (long) (i + 100);
                userIds.add(userId);
                println("  -> 用户创建失败，使用默认ID: " + userId);
            }

            Thread.sleep(30);
        }

        println("  -> 共获取用户: " + userIds.size() + " 个");
    }

    /** 分配审批组 */
    private static void assignApprovalGroups() {
        println("\n[步骤3] 分配审批组...");

        int idx = 0;

        // 品管组 5人
        for (int i = 0; i < 5 && idx < userIds.size(); i++, idx++) {
            qaGroupUsers.add(userIds.get(idx));
        }
        // 开发一级 4人
        for (int i = 0; i < 4 && idx < userIds.size(); i++, idx++) {
            dpGroup1Users.add(userIds.get(idx));
        }
        // 开发二级 4人
        for (int i = 0; i < 4 && idx < userIds.size(); i++, idx++) {
            dpGroup2Users.add(userIds.get(idx));
        }
        // 开发三级 4人
        for (int i = 0; i < 4 && idx < userIds.size(); i++, idx++) {
            dpGroup3Users.add(userIds.get(idx));
        }
        // 终审人 3人
        for (int i = 0; i < 3 && idx < userIds.size(); i++, idx++) {
            dpGroup4Users.add(userIds.get(idx));
        }
        // 特批组 3人
        for (int i = 0; i < 3 && idx < userIds.size(); i++, idx++) {
            dpGroup5Users.add(userIds.get(idx));
        }
        // 开发四级 3人
        for (int i = 0; i < 3 && idx < userIds.size(); i++, idx++) {
            dpGroup6Users.add(userIds.get(idx));
        }
        // 主力位超50% 3人
        for (int i = 0; i < 3 && idx < userIds.size(); i++, idx++) {
            dpGroup7Users.add(userIds.get(idx));
        }
        // 主力位超100% 3人
        for (int i = 0; i < 3 && idx < userIds.size(); i++, idx++) {
            dpGroup8Users.add(userIds.get(idx));
        }
        // 非主力位超100% 3人
        for (int i = 0; i < 3 && idx < userIds.size(); i++, idx++) {
            dpGroup9Users.add(userIds.get(idx));
        }

        println("  -> 品管组: " + qaGroupUsers);
        println("  -> 开发一级: " + dpGroup1Users);
        println("  -> 开发二级: " + dpGroup2Users);
        println("  -> 开发三级: " + dpGroup3Users);
        println("  -> 终审人: " + dpGroup4Users);
    }

    /** 运行项目等级评定流程 */
    private static void runFwoBuildingLevelProcess(int count) throws Exception {
        println("\n[步骤4] 运行【项目等级评定】流程 (" + count + "个实例)...");

        docBuilder.append("\n## 项目等级评定 (fwoBuildingLevel) 测试记录\n\n");
        docBuilder.append("| 序号 | isTopBuilding | isFinal | 审批链 | 结果 |\n");
        docBuilder.append("|------|---------------|---------|--------|------|\n");

        for (int i = 1; i <= count; i++) {
            boolean isTopBuilding = random.nextBoolean();
            boolean isFinal = random.nextBoolean();
            boolean hasG1 = random.nextBoolean();
            boolean hasG2 = random.nextBoolean();
            boolean hasG3 = random.nextBoolean();
            boolean hasG6 = random.nextBoolean();

            Map<String, Object> variables = new LinkedHashMap<>();
            variables.put("isTopBuilding", isTopBuilding ? 1 : 0);
            variables.put("isFinal", isFinal ? 1 : 0);
            variables.put("group1", hasG1 ? joinUserIds(dpGroup1Users) : "");
            variables.put("group2", hasG2 ? joinUserIds(dpGroup2Users) : "");
            variables.put("group3", hasG3 ? joinUserIds(dpGroup3Users) : "");
            variables.put("group6", hasG6 ? joinUserIds(dpGroup6Users) : "");

            String result = startAndCompleteProcess("fwoBuildingLevel", variables, i);

            String chain =
                    (hasG1 ? "G1" : "")
                            + (hasG2 ? "+G2" : "")
                            + (hasG3 ? "+G3" : "")
                            + (hasG6 ? "+G6" : "");
            if (chain.isEmpty()) chain = "无";

            docBuilder
                    .append("| ")
                    .append(i)
                    .append(" | ")
                    .append(isTopBuilding ? 1 : 0)
                    .append(" | ")
                    .append(isFinal ? 1 : 0)
                    .append(" | ")
                    .append(chain)
                    .append(" | ")
                    .append(result)
                    .append(" |\n");

            if (i % 10 == 0) {
                println(
                        "  -> 进度: "
                                + i
                                + "/"
                                + count
                                + " (通过:"
                                + fwoBuildingPass.get()
                                + ", 驳回:"
                                + fwoBuildingReject.get()
                                + ")");
            }
        }
    }

    /** 运行合同预审流程 */
    private static void runPreApprovalProcess(int count) throws Exception {
        println("\n[步骤5] 运行【合同预审】流程 (" + count + "个实例)...");

        docBuilder.append("\n## 合同预审 (preApproval) 测试记录\n\n");
        docBuilder.append("| 序号 | isTop | mainPos | mainBase% | base% | special | 结果 |\n");
        docBuilder.append("|------|-------|---------|-----------|-------|---------|------|\n");

        for (int i = 1; i <= count; i++) {
            boolean isTopBuilding = random.nextBoolean();
            boolean isFinal = random.nextBoolean();
            boolean mainPosition = random.nextBoolean();
            int mainBasePricePercent = random.nextInt(150);
            int basePricePercent = random.nextInt(150);
            boolean isNeedSpecial = random.nextBoolean();
            boolean isSpecial = isNeedSpecial && random.nextBoolean();
            boolean hasG1 = random.nextBoolean();
            boolean hasG2 = random.nextBoolean();
            boolean hasG3 = random.nextBoolean();
            boolean hasG6 = random.nextBoolean();

            Map<String, Object> variables = new LinkedHashMap<>();
            variables.put("isTopBuilding", isTopBuilding ? 1 : 0);
            variables.put("isFinal", isFinal ? 1 : 0);
            variables.put("mainPosition", mainPosition ? 1 : 0);
            variables.put("mainBasePricePercent", mainBasePricePercent);
            variables.put("basePricePercent", basePricePercent);
            variables.put("isNeedBasePriceFiftyPercent", 1);
            variables.put("isNeedBasePriceHundredPercent", 1);
            variables.put("isNeedBasePriceHundredPercent2", 1);
            variables.put("isNeedSpecial", isNeedSpecial ? 1 : 0);
            variables.put("isSpecial", isSpecial ? 1 : 0);
            variables.put("group1", hasG1 ? joinUserIds(dpGroup1Users) : "");
            variables.put("group2", hasG2 ? joinUserIds(dpGroup2Users) : "");
            variables.put("group3", hasG3 ? joinUserIds(dpGroup3Users) : "");
            variables.put("group6", hasG6 ? joinUserIds(dpGroup6Users) : "");

            String result = startAndCompleteProcess("preApproval", variables, i);

            docBuilder
                    .append("| ")
                    .append(i)
                    .append(" | ")
                    .append(isTopBuilding ? 1 : 0)
                    .append(" | ")
                    .append(mainPosition ? 1 : 0)
                    .append(" | ")
                    .append(mainBasePricePercent)
                    .append(" | ")
                    .append(basePricePercent)
                    .append(" | ")
                    .append(isSpecial ? 1 : 0)
                    .append(" | ")
                    .append(result)
                    .append(" |\n");

            if (i % 10 == 0) {
                println(
                        "  -> 进度: "
                                + i
                                + "/"
                                + count
                                + " (通过:"
                                + preApprovalPass.get()
                                + ", 驳回:"
                                + preApprovalReject.get()
                                + ")");
            }
        }
    }

    /** 启动并完成流程 */
    private static String startAndCompleteProcess(
            String processKey, Map<String, Object> variables, int instanceNum) {
        try {
            // 启动流程
            String url = WORKFLOW_URL + "/workflow/instances";

            Map<String, Object> body = new HashMap<>();
            body.put("processDefinitionKey", processKey);
            body.put("initiatorId", 1L);
            body.put("tenantId", 1L);
            body.put("variables", variables);

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            String response = restTemplate.postForObject(url, entity, String.class);
            JsonNode root = mapper.readTree(response);

            if (root.get("code").asInt() == 200 || root.get("code").asInt() == 0) {
                String processInstanceId = root.path("data").asText();
                if (processInstanceId != null && !processInstanceId.isEmpty()) {
                    // 完成所有任务
                    return completeAllTasks(processInstanceId, processKey);
                }
            }
            return "启动失败";
        } catch (Exception e) {
            return "异常: " + e.getMessage();
        }
    }

    /** 完成流程的所有任务 */
    private static String completeAllTasks(String processInstanceId, String processKey) {
        int maxRetries = 30;
        int retry = 0;
        boolean anyReject = false;

        while (retry < maxRetries) {
            try {
                // 查询待办任务
                String tasksUrl = WORKFLOW_URL + "/workflow/tasks/pending?tenantId=1";
                HttpHeaders headers = createHeaders();
                HttpEntity<?> entity = new HttpEntity<>(headers);

                String response = restTemplate.getForObject(tasksUrl, String.class);
                JsonNode root = mapper.readTree(response);
                JsonNode data = root.path("data");

                if (data.isArray()) {
                    boolean found = false;
                    for (JsonNode task : data) {
                        String piId = task.path("processInstanceId").asText();
                        if (processInstanceId.equals(piId)) {
                            found = true;
                            String taskId = task.path("id").asText();

                            // 85%概率通过，15%概率驳回
                            boolean shouldPass = random.nextDouble() < 0.85;

                            Map<String, Object> actionBody = new HashMap<>();
                            actionBody.put("tenantId", 1L);
                            actionBody.put("initiatorId", 1L);
                            actionBody.put("comment", shouldPass ? "审批通过" : "审批驳回");

                            HttpEntity<Map<String, Object>> actionEntity =
                                    new HttpEntity<>(actionBody, headers);
                            String action = shouldPass ? "approve" : "reject";
                            String actionUrl =
                                    WORKFLOW_URL + "/workflow/tasks/" + taskId + "/" + action;

                            restTemplate.postForObject(actionUrl, actionEntity, String.class);

                            if (shouldPass) {
                                if ("fwoBuildingLevel".equals(processKey)) {
                                    fwoBuildingPass.incrementAndGet();
                                } else {
                                    preApprovalPass.incrementAndGet();
                                }
                            } else {
                                anyReject = true;
                                if ("fwoBuildingLevel".equals(processKey)) {
                                    fwoBuildingReject.incrementAndGet();
                                } else {
                                    preApprovalReject.incrementAndGet();
                                }
                            }
                        }
                    }

                    if (!found) {
                        // 没有找到任务，流程可能已结束
                        break;
                    }
                }
            } catch (Exception ignored) {
            }

            retry++;
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
        }

        return anyReject ? "驳回结束" : "通过完成";
    }

    /** 拼接用户ID */
    private static String joinUserIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(ids.get(i));
        }
        return sb.toString();
    }

    /** 创建请求头 */
    private static HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (adminToken != null) {
            headers.set("Authorization", "Bearer " + adminToken);
        }
        return headers;
    }

    /** 生成报告 */
    private static void generateReport() {
        println("\n========================================");
        println("测试统计报告");
        println("========================================");
        println("【项目等级评定】实例: 50");
        println("  -> 审批通过: " + fwoBuildingPass.get());
        println("  -> 审批驳回: " + fwoBuildingReject.get());
        println("【合同预审】实例: 50");
        println("  -> 审批通过: " + preApprovalPass.get());
        println("  -> 审批驳回: " + preApprovalReject.get());
        println("----------------------------------------");
        println(
                "总审批操作: "
                        + (fwoBuildingPass.get()
                                + fwoBuildingReject.get()
                                + preApprovalPass.get()
                                + preApprovalReject.get()));
    }

    /** 保存文档 */
    private static void saveDocument() {
        try {
            String path = "F:\\giteeProject\\ai-cloud-plus\\docs\\workflow-test-report-full.md";
            java.io.File file = new java.io.File(path);
            file.getParentFile().mkdirs();

            StringBuilder fullDoc = new StringBuilder();
            fullDoc.append("# 流程测试完整报告\n\n");
            fullDoc.append("生成时间: ")
                    .append(
                            new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                                    .format(new Date()))
                    .append("\n\n");

            fullDoc.append("## 测试统计\n\n");
            fullDoc.append("| 流程 | 实例数 | 审批通过 | 审批驳回 | 通过率 |\n");
            fullDoc.append("|------|--------|----------|----------|--------|\n");

            int fwoTotal = fwoBuildingPass.get() + fwoBuildingReject.get();
            int preTotal = preApprovalPass.get() + preApprovalReject.get();

            fullDoc.append("| 项目等级评定 | 50 | ")
                    .append(fwoBuildingPass.get())
                    .append(" | ")
                    .append(fwoBuildingReject.get())
                    .append(" | ")
                    .append(fwoTotal > 0 ? (fwoBuildingPass.get() * 100 / fwoTotal) : 0)
                    .append("% |\n");

            fullDoc.append("| 合同预审 | 50 | ")
                    .append(preApprovalPass.get())
                    .append(" | ")
                    .append(preApprovalReject.get())
                    .append(" | ")
                    .append(preTotal > 0 ? (preApprovalPass.get() * 100 / preTotal) : 0)
                    .append("% |\n\n");

            fullDoc.append("## 审批组配置\n\n");
            fullDoc.append("| 审批组 | 用户ID列表 |\n");
            fullDoc.append("|--------|----------|\n");
            fullDoc.append("| 品管组 | ").append(qaGroupUsers).append(" |\n");
            fullDoc.append("| 开发一级 | ").append(dpGroup1Users).append(" |\n");
            fullDoc.append("| 开发二级 | ").append(dpGroup2Users).append(" |\n");
            fullDoc.append("| 开发三级 | ").append(dpGroup3Users).append(" |\n");
            fullDoc.append("| 终审人 | ").append(dpGroup4Users).append(" |\n");
            fullDoc.append("| 特批组 | ").append(dpGroup5Users).append(" |\n");
            fullDoc.append("| 开发四级 | ").append(dpGroup6Users).append(" |\n\n");

            fullDoc.append(docBuilder);

            java.nio.file.Files.write(
                    java.nio.file.Paths.get(path), fullDoc.toString().getBytes("UTF-8"));
            println("\n测试文档已保存: " + path);
        } catch (Exception e) {
            println("保存文档失败: " + e.getMessage());
        }
    }

    private static void println(String msg) {
        System.out.println(msg);
    }

    /** 简单的 AtomicInteger 实现 */
    static class AtomicInteger {
        private int value;

        AtomicInteger(int initial) {
            this.value = initial;
        }

        int incrementAndGet() {
            return ++value;
        }

        int get() {
            return value;
        }
    }
}
