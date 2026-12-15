package org.ylzl.eden.demo.app.role.executor.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.MultiResponse;
import org.ylzl.eden.demo.app.menu.assembler.MenuAssembler;
import org.ylzl.eden.demo.client.menu.dto.MenuTreeDTO;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.query.RoleMenusQry;
import org.ylzl.eden.demo.domain.menu.entity.Menu;
import org.ylzl.eden.demo.domain.menu.gateway.MenuGateway;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.spring.framework.error.ClientAssert;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 查询角色菜单树执行器
 */
@Component
public class RoleMenusQryExe {

	@Autowired
	private RoleGateway roleGateway;
	@Autowired
	private MenuGateway menuGateway;
	@Autowired
	private MenuAssembler menuAssembler;

	public MultiResponse<MenuTreeDTO> execute(RoleMenusQry qry) {
		ClientAssert.isTrue(roleGateway.findById(qry.getRoleId()).isPresent(),
			RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");

		List<Long> menuIds = roleGateway.findMenuIdsByRoleId(qry.getRoleId());
		if (menuIds == null || menuIds.isEmpty()) {
			return MultiResponse.of(Collections.emptyList());
		}

		List<Menu> visibleMenus = menuGateway.findByIds(menuIds).stream()
			.filter(Menu::isVisible)
			.collect(Collectors.toList());
		return MultiResponse.of(menuAssembler.buildTree(visibleMenus));
	}
}
