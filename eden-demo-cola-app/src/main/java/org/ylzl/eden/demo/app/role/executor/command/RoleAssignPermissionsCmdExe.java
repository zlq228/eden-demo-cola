package org.ylzl.eden.demo.app.role.executor.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.command.RoleAssignPermissionsCmd;
import org.ylzl.eden.demo.domain.permission.entity.Permission;
import org.ylzl.eden.demo.domain.permission.gateway.PermissionGateway;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.spring.framework.error.ClientAssert;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色分配权限指令执行器
 */
@Component
public class RoleAssignPermissionsCmdExe {

	private static final int MAX_ASSIGN_COUNT = 200;

	@Autowired
	private RoleGateway roleGateway;
	@Autowired
	private PermissionGateway permissionGateway;

	public Response execute(RoleAssignPermissionsCmd cmd) {
		Role role = roleGateway.findById(cmd.getRoleId()).orElse(null);
		ClientAssert.notNull(role, RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");
		role.assertAssignable();

		List<Long> rawIds = cmd.getPermissionIds();
		if (rawIds == null || rawIds.isEmpty()) {
			role.assertCanClearPermissions();
			roleGateway.saveRolePermissions(role.getId(), Collections.emptyList());
			return Response.buildSuccess();
		}

		// 禁止包含 null 元素，并保序去重防联合主键冲突
		Set<Long> distinctSet = new LinkedHashSet<>();
		for (Long id : rawIds) {
			ClientAssert.notNull(id, RoleErrorCode.ROLE_ASSIGN_ITEM_NULL, "权限ID列表中不能包含空元素");
			distinctSet.add(id);
		}
		List<Long> distinctIds = new ArrayList<>(distinctSet);
		ClientAssert.isTrue(distinctIds.size() <= MAX_ASSIGN_COUNT,
			RoleErrorCode.ROLE_ASSIGN_LIMIT_EXCEEDED, "单角色最多分配200个权限");

		// 批量回查校验全部存在（Fail-Fast 防悬空脏关联）
		List<Permission> existing = permissionGateway.findByIds(distinctIds);
		Set<Long> existingIds = existing.stream().map(Permission::getId).collect(Collectors.toSet());
		List<Long> missingIds = distinctIds.stream()
			.filter(id -> !existingIds.contains(id))
			.collect(Collectors.toList());
		ClientAssert.isTrue(missingIds.isEmpty(),
			RoleErrorCode.ROLE_PERMISSION_NOT_FOUND, "存在无效的权限ID: " + missingIds);

		roleGateway.saveRolePermissions(role.getId(), distinctIds);
		return Response.buildSuccess();
	}
}
