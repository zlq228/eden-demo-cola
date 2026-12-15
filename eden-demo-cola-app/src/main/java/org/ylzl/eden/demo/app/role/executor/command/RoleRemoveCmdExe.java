package org.ylzl.eden.demo.app.role.executor.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.command.RoleRemoveCmd;
import org.ylzl.eden.demo.domain.rbac.domainservice.RbacDomainService;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.spring.framework.error.ClientAssert;

/**
 * 删除角色指令执行器（三道防线：非系统内置 + 已禁用 + 无用户占用）
 */
@Component
public class RoleRemoveCmdExe {

	@Autowired
	private RoleGateway roleGateway;
	@Autowired
	private RbacDomainService rbacDomainService;

	public Response execute(RoleRemoveCmd cmd) {
		Role role = roleGateway.findById(cmd.getId()).orElse(null);
		ClientAssert.notNull(role, RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");

		role.assertDeletable();
		ClientAssert.isTrue(!rbacDomainService.isRoleInUse(role.getId()),
			RoleErrorCode.ROLE_IN_USE, "角色正在被用户使用，无法删除");

		roleGateway.deleteById(role.getId());
		return Response.buildSuccess();
	}
}
