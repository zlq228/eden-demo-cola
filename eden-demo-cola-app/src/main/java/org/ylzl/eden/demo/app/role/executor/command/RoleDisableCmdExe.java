package org.ylzl.eden.demo.app.role.executor.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.command.RoleStatusCmd;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.spring.framework.error.ClientAssert;

/**
 * 禁用角色指令执行器
 */
@Component
public class RoleDisableCmdExe {

	@Autowired
	private RoleGateway roleGateway;

	public Response execute(RoleStatusCmd cmd) {
		Role role = roleGateway.findById(cmd.getId()).orElse(null);
		ClientAssert.notNull(role, RoleErrorCode.ROLE_NOT_FOUND, "角色不存在");

		role.disable();
		roleGateway.save(role);
		return Response.buildSuccess();
	}
}
