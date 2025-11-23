package com.sky.tools;

import com.sky.entity.Employee;
import com.sky.mapper.EmployeeMapper;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class AssistantTools {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Tool(name = "获取所有员工信息", value = "获取系统已经注册的所有员工信息")
    public String getEmployee() {
        List<Employee> employees = employeeMapper.getAll();

        StringBuilder sb = new StringBuilder();
        sb.append("以下是系统中的员工信息概览：\n\n");
        sb.append("| ID | 姓名 | 用户名 | 手机号 | 状态 |\n");
        sb.append("|----|------|--------|--------|------|\n");

        for (Employee e : employees) {
            String statusText = "未知";
            if (e.getStatus() != null) {
                statusText = e.getStatus() == 1 ? "启用" : "禁用";
            }
            sb.append("| ")
                    .append(e.getId()).append(" | ")
                    .append(e.getName()).append(" | ")
                    .append(e.getUsername()).append(" | ")
                    .append(e.getPhone()).append(" | ")
                    .append(statusText).append(" |\n");
        }

        sb.append("\n**提示**：如果需要查看某个员工的详细信息，请提供员工的 **ID**。");
        return sb.toString();
    }

    @Tool(name = "根据id获取员工信息", value = "根据员工id获取员工详细信息")
    public String getEmployeeById(Long id) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null) {
            return "员工不存在";
        }

        String statusText = employee.getStatus() == 1 ? "启用" : "禁用";
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("员工详细信息：\n\n");
        sb.append("- **ID**: ").append(employee.getId()).append("\n");
        sb.append("- **姓名**: ").append(employee.getName()).append("\n");
        sb.append("- **用户名**: ").append(employee.getUsername()).append("\n");
        sb.append("- **手机号**: ").append(employee.getPhone()).append("\n");
        sb.append("- **状态**: ").append(statusText).append("\n");
        if (employee.getCreateTime() != null) {
            sb.append("- **创建时间**: ").append(employee.getCreateTime().format(dtf)).append("\n");
        }

        return sb.toString();
    }
}
