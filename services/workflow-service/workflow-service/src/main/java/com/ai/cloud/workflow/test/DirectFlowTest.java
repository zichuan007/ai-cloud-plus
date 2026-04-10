package com.ai.cloud.workflow.test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import org.flowable.engine.*;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import com.ai.cloud.workflow.WorkflowServiceApplication;

/** 流程测试 - 直接使用 Flowable API 绕过安全验证 */
public class DirectFlowTest {

    private static final Random random = new Random();
    private static final StringBuilder docBuilder = new StringBuilder();

    private static final AtomicInteger fwoBuildingPass = new AtomicInteger(0);
    private static final AtomicInteger fwoBuildingReject = new AtomicInteger(0);
    private static final AtomicInteger preApprovalPass = new AtomicInteger(0);
    private static final AtomicInteger preApprovalReject = new AtomicInteger(0);

    private static RuntimeService runtimeService;
    private static TaskService taskService;
    private static RepositoryService repositoryService;

    // 模拟用户ID
    private static final List<String> qaGroupUsers =
            Arrays.asList("101", "102", "103", "104", "105");
    private static final List<String> dpGroup1Users = Arrays.asList("106", "107", "108", "109");
    private static final List<String> dpGroup2Users = Arrays.asList("110", "111", "112", "113");
    private static final List<String> dpGroup3Users = Arrays.asList("114", "115", "116", "117");
    private static final List<String> dpGroup4Users = Arrays.asList("118", "119", "120");
    private static final List<String> dpGroup5Users = Arrays.asList("121", "122", "123");
    private static final List<String> dpGroup6Users = Arrays.asList("124", "125", "126");
    private static final List<String> dpGroup7Users = Arrays.asList("127", "128");
    private static final List<String> dpGroup8Users = Arrays.asList("129", "130");
    private static final List<String> dpGroup9Users = Arrays.asList("131", "132");

    public static void main(String[] args) {
        println("========================================");
        println("流程测试 - 直接API模式");
        println("========================================");

        ConfigurableApplicationContext context = null;
        try {
            context = SpringApplication.run(WorkflowServiceApplication.class, args);

            runtimeService = context.getBean(RuntimeService.class);
            taskService = context.getBean(TaskService.class);
            repositoryService = context.getBean(RepositoryService.class);

            println("\n[步骤1] 检查流程定义...");
            var definitions = repositoryService.createProcessDefinitionQuery().list();
            for (var pd : definitions) {
                println("  -> " + pd.getKey() + " : " + pd.getName());
            }

            println("\n[步骤2] 运行【项目等级评定】流程 (50个实例)...");
            runProcess("fwoBuildingLevel", 50);

            println("\n[步骤3] 运行【合同预审】流程 (50个实例)...");
            runProcess("preApproval", 50);

            generateReport();
            saveDocument();

            println("\n========================================");
            println("测试完成!");
            println("========================================");

        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    private static void runProcess(String processKey, int count) {
        println("\n运行流程: " + processKey + " (" + count + "个实例)");

        for (int i = 1; i <= count; i++) {
            Map<String, Object> variables = createVariables(processKey);

            try {
                ProcessInstance instance =
                        runtimeService.startProcessInstanceByKey(processKey, variables);
                String result = completeAllTasks(instance.getId(), processKey);

                if (i % 10 == 0) {
                    int pass =
                            "fwoBuildingLevel".equals(processKey)
                                    ? fwoBuildingPass.get()
                                    : preApprovalPass.get();
                    int reject =
                            "fwoBuildingLevel".equals(processKey)
                                    ? fwoBuildingReject.get()
                                    : preApprovalReject.get();
                    println(
                            "  -> 进度: "
                                    + i
                                    + "/"
                                    + count
                                    + " (通过:"
                                    + pass
                                    + ", 驳回:"
                                    + reject
                                    + ")");
                }
            } catch (Exception e) {
                println("  -> 实例" + i + "失败: " + e.getMessage());
            }
        }
    }

    private static Map<String, Object> createVariables(String processKey) {
        Map<String, Object> vars = new LinkedHashMap<>();
        vars.put("isTopBuilding", random.nextBoolean() ? 1 : 0);
        vars.put("isFinal", random.nextBoolean() ? 1 : 0);
        vars.put("group1", random.nextBoolean() ? String.join(",", dpGroup1Users) : "");
        vars.put("group2", random.nextBoolean() ? String.join(",", dpGroup2Users) : "");
        vars.put("group3", random.nextBoolean() ? String.join(",", dpGroup3Users) : "");
        vars.put("group6", random.nextBoolean() ? String.join(",", dpGroup6Users) : "");

        if ("preApproval".equals(processKey)) {
            vars.put("mainPosition", random.nextBoolean() ? 1 : 0);
            vars.put("mainBasePricePercent", random.nextInt(150));
            vars.put("basePricePercent", random.nextInt(150));
            vars.put("isNeedBasePriceFiftyPercent", 1);
            vars.put("isNeedBasePriceHundredPercent", 1);
            vars.put("isNeedBasePriceHundredPercent2", 1);
            vars.put("isNeedSpecial", random.nextBoolean() ? 1 : 0);
            vars.put("isSpecial", random.nextBoolean() ? 1 : 0);
        }

        return vars;
    }

    private static String completeAllTasks(String processInstanceId, String processKey) {
        int maxRetries = 30;

        for (int retry = 0; retry < maxRetries; retry++) {
            List<Task> tasks =
                    taskService.createTaskQuery().processInstanceId(processInstanceId).list();

            if (tasks.isEmpty()) {
                return "完成";
            }

            for (Task task : tasks) {
                boolean shouldPass = random.nextDouble() < 0.85;
                Map<String, Object> vars = new HashMap<>();
                vars.put("result", shouldPass ? "pass" : "reject");

                String assignee = getAssignee(task.getTaskDefinitionKey());
                taskService.claim(task.getId(), assignee);
                taskService.complete(task.getId(), vars);

                if ("fwoBuildingLevel".equals(processKey)) {
                    if (shouldPass) fwoBuildingPass.incrementAndGet();
                    else fwoBuildingReject.incrementAndGet();
                } else {
                    if (shouldPass) preApprovalPass.incrementAndGet();
                    else preApprovalReject.incrementAndGet();
                }
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
        }

        return "超时";
    }

    private static String getAssignee(String taskKey) {
        List<String> users;
        switch (taskKey) {
            case "qa_group1":
            case "qa_group3":
                users = qaGroupUsers;
                break;
            case "dp_group1":
                users = dpGroup1Users;
                break;
            case "dp_group2":
                users = dpGroup2Users;
                break;
            case "dp_group3":
                users = dpGroup3Users;
                break;
            case "dp_group4":
                users = dpGroup4Users;
                break;
            case "dp_group5":
                users = dpGroup5Users;
                break;
            case "dp_group6":
                users = dpGroup6Users;
                break;
            case "dp_group7":
                users = dpGroup7Users;
                break;
            case "dp_group8":
                users = dpGroup8Users;
                break;
            case "dp_group9":
                users = dpGroup9Users;
                break;
            default:
                users = qaGroupUsers;
        }
        return users.get(random.nextInt(users.size()));
    }

    private static void generateReport() {
        println("\n========================================");
        println("测试统计");
        println("========================================");
        println("【项目等级评定】通过: " + fwoBuildingPass.get() + ", 驳回: " + fwoBuildingReject.get());
        println("【合同预审】通过: " + preApprovalPass.get() + ", 驳回: " + preApprovalReject.get());
    }

    private static void saveDocument() {
        try {
            String path = "F:\\giteeProject\\ai-cloud-plus\\docs\\workflow-test-report-full.md";
            StringBuilder doc = new StringBuilder();
            doc.append("# 流程测试完整报告\n\n");
            doc.append("生成时间: ")
                    .append(
                            new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                                    .format(new Date()))
                    .append("\n\n");

            doc.append("## 测试统计\n\n");
            doc.append("| 流程 | 实例数 | 通过 | 驳回 | 通过率 |\n");
            doc.append("|------|--------|------|------|--------|\n");

            int fwoTotal = fwoBuildingPass.get() + fwoBuildingReject.get();
            int preTotal = preApprovalPass.get() + preApprovalReject.get();

            doc.append("| 项目等级评定 | 50 | ")
                    .append(fwoBuildingPass.get())
                    .append(" | ")
                    .append(fwoBuildingReject.get())
                    .append(" | ")
                    .append(fwoTotal > 0 ? (fwoBuildingPass.get() * 100 / fwoTotal) : 0)
                    .append("% |\n");

            doc.append("| 合同预审 | 50 | ")
                    .append(preApprovalPass.get())
                    .append(" | ")
                    .append(preApprovalReject.get())
                    .append(" | ")
                    .append(preTotal > 0 ? (preApprovalPass.get() * 100 / preTotal) : 0)
                    .append("% |\n\n");

            doc.append("## 审批组配置\n\n");
            doc.append("品管组: ").append(qaGroupUsers).append("\n");
            doc.append("开发一级: ").append(dpGroup1Users).append("\n");
            doc.append("开发二级: ").append(dpGroup2Users).append("\n");
            doc.append("开发三级: ").append(dpGroup3Users).append("\n");
            doc.append("终审人: ").append(dpGroup4Users).append("\n");

            java.nio.file.Files.write(
                    java.nio.file.Paths.get(path), doc.toString().getBytes("UTF-8"));
            println("\n报告已保存: " + path);
        } catch (Exception e) {
            println("保存失败: " + e.getMessage());
        }
    }

    private static void println(String msg) {
        System.out.println(msg);
    }
}
