package org.ylzl.eden.demo.app.role.executor.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.dto.command.RoleAddCmd;
import org.ylzl.eden.demo.domain.role.domainservice.RoleDomainService;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;

@Component
public class RoleAddCmdExe {

	@Autowired
	private RoleDomainService roleDomainService;
	@Autowired
	private RoleGateway roleGateway;

	/**
	 * 执行新增角色指令
	 *
	 * @param cmd 新增角色指令
	 * @return 响应结果
	 */
	public Response execute(RoleAddCmd cmd) {
		Role role = roleDomainService.registerRole(
			cmd.getCode(),
			cmd.getName(),
			cmd.getDescription(),
			cmd.getSort()
		);
		roleGateway.save(role);
		return Response.buildSuccess();
	}
}
