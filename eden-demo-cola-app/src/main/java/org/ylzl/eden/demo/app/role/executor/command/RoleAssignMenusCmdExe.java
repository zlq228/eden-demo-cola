package org.ylzl.eden.demo.app.role.executor.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.command.RoleAssignMenusCmd;
import org.ylzl.eden.demo.domain.menu.entity.Menu;
import org.ylzl.eden.demo.domain.menu.gateway.MenuGateway;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.spring.framework.error.ClientAssert;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色分配菜单指令执行器
 */
@Component
public class RoleAssignMenusCmdExe {

	private static final int MAX_ASSIGN_COUNT = 200;

	@Autowired
	private RoleGateway roleGateway;
	@Autowired
	private MenuGateway menuGateway;

	public Response execute(RoleAssignMenusCmd cmd) {
		Role role = roleGateway.findById(cmd.getRoleId()).orElse(null);
		ClientAssert.notNull(role, RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");
		role.assertAssignable();

		List<Long> rawIds = cmd.getMenuIds();
		if (rawIds == null || rawIds.isEmpty()) {
			roleGateway.saveRoleMenus(role.getId(), Collections.emptyList());
			return Response.buildSuccess();
		}

		// 禁止包含 null 元素，并保序去重防联合主键冲突
		Set<Long> distinctSet = new LinkedHashSet<>();
		for (Long id : rawIds) {
			ClientAssert.notNull(id, RoleErrorCode.ROLE_ASSIGN_ITEM_NULL, "菜单ID列表中不能包含空元素");
			distinctSet.add(id);
		}
		List<Long> distinctIds = new ArrayList<>(distinctSet);
		ClientAssert.isTrue(distinctIds.size() <= MAX_ASSIGN_COUNT,
			RoleErrorCode.ROLE_ASSIGN_LIMIT_EXCEEDED, "单角色最多分配200个菜单");

		// 批量回查校验全部存在且均可见
		List<Menu> existing = menuGateway.findByIds(distinctIds);
		Set<Long> existingIds = existing.stream().map(Menu::getId).collect(Collectors.toSet());
		List<Long> missingIds = distinctIds.stream()
			.filter(id -> !existingIds.contains(id))
			.collect(Collectors.toList());
		ClientAssert.isTrue(missingIds.isEmpty(),
			RoleErrorCode.ROLE_MENU_NOT_FOUND, "存在无效的菜单ID: " + missingIds);

		List<Long> hiddenIds = existing.stream()
			.filter(menu -> !menu.isVisible())
			.map(Menu::getId)
			.collect(Collectors.toList());
		ClientAssert.isTrue(hiddenIds.isEmpty(),
			RoleErrorCode.ROLE_MENU_HIDDEN_FORBIDDEN, "隐藏状态的菜单禁止分配: " + hiddenIds);

		roleGateway.saveRoleMenus(role.getId(), distinctIds);
		return Response.buildSuccess();
	}
}
